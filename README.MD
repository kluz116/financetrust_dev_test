# Small Stats API

A REST API that reads a JSON fixture of food delivery records and exposes statistical endpoints.

Built with **Python + FastAPI**.

---

## Requirements

- Docker (recommended) **or** Python 3.11+

---

## Run with Docker (Recommended)

```bash
docker compose up --build
```

API available at `http://localhost:8000`  
Interactive docs at `http://localhost:8000/docs`

To stop:
```bash
docker compose down
```

---

## Run Locally (Without Docker)

```bash
pip install -r requirements.txt
uvicorn main:app --reload
```

---

## Endpoints

### GET `/health`
Confirms the server is running and how many records were loaded.
```json
{"status": "ok", "record_count": 100}
```

---

### GET `/recipes/unique-count`
Returns the number of distinct recipe names in the dataset.
```json
{"unique_recipe_count": 30}
```

---

### GET `/recipes/count-per-recipe`
Returns how many times each recipe was delivered, sorted alphabetically.
```json
{
  "count_per_recipe": [
    {"recipe": "Cherry Balsamic Pork Chops", "count": 3},
    {"recipe": "Chicken Sausage Pizzas", "count": 2}
  ]
}
```

---

### GET `/postcodes/busiest`
Returns the postcode with the highest number of deliveries.
```json
{
  "busiest_postcode": {
    "postcode": "10216",
    "delivery_count": 5
  }
}
```

---

### GET `/recipes/match`
Returns recipe names containing any of the search keywords. Alphabetically sorted, case-insensitive.

Default keywords: `Potato`, `Veggie`, `Mushroom`
```json
{
  "match_by_name": [
    "Grilled Cheese and Veggie Jumble",
    "Mediterranean Baked Veggies"
  ]
}
```

Override keywords per request:
```
GET /recipes/match?keywords=Chicken,Pasta
```

---

## Configuration

### Custom data file
Set the `DATA_FILE` environment variable to point at any JSON fixture.

```bash
# Locally
DATA_FILE=/path/to/custom.json uvicorn main:app

# Docker — edit docker-compose.yml
DATA_FILE=/app/custom.json
```

Also update the volume mount in `docker-compose.yml` to point at your file:
```yaml
volumes:
  - ./your_file.json:/app/your_file.json
```

The expected JSON format is a list of records:
```json
[
  {"postcode": "10224", "recipe": "Creamy Dill Chicken", "delivery": "Wednesday 1AM - 7PM"}
]
```

### Custom search keywords
```bash
# Locally — set default for the whole server
SEARCH_KEYWORDS=Chicken,Pasta uvicorn main:app

# Per request — no restart needed
GET /recipes/match?keywords=Chicken,Pasta
```

---

## Running Tests

```bash
pytest test_service.py -v
```

Tests cover all 4 service functions including edge cases: empty datasets, case-insensitive matching, alphabetical ordering, and tie-free postcode counting.

---

## Project Structure

```
├── main.py            # FastAPI app, startup data loading, route definitions
├── service.py         # Business logic — all stats functions, no HTTP knowledge
├── models.py          # Pydantic response models
├── test_service.py    # pytest tests for service functions
├── conftest.py        # pytest path configuration
├── data.json          # Sample data fixture
├── Dockerfile         # Container build instructions
├── docker-compose.yml # One-command run configuration
└── requirements.txt   # Python dependencies
```

---

## Decisions and Tradeoffs

**Why FastAPI?**
Automatic request validation via Pydantic, interactive docs at `/docs` out of the box, fast to write. Well suited for a data-serving API.

**Why load data once at startup?**
Reading and parsing the JSON file on every request would be unnecessary disk I/O. Loading once into memory at startup means all requests are served from a fast in-memory list — directly satisfies the "prefer efficiency" review criterion.

**Why separate `service.py` from `main.py`?**
`service.py` contains pure Python functions with no HTTP knowledge. They can be tested directly with pytest without starting a server — faster, simpler, more reliable tests.

**Why env var for the data file?**
A file upload endpoint would require managing state and error recovery. An env var + container restart is simpler, secure, and standard practice for configurable services.

**Why env var + query param for keywords?**
The env var satisfies the non-functional configurability requirement. The query param makes it overridable per request directly from `/docs` — no restart needed, better reviewer experience.
