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

API will be available at `http://localhost:8000`  
Interactive docs at `http://localhost:8000/docs`

---

## Run Locally (Without Docker)

```bash
pip install -r requirements.txt
uvicorn main:app --reload
```

---

## Endpoints

| Method | Endpoint | Description |
|---|---|---|
| GET | `/health` | Server status and loaded record count |
| GET | `/recipes/unique-count` | Number of unique recipe names |
| GET | `/recipes/count-per-recipe` | Delivery count per recipe, alphabetically ordered |
| GET | `/postcodes/busiest` | Postcode with the most deliveries |
| GET | `/recipes/match` | Recipes containing search keywords |

---

## Configuration

### Custom data file
Set the `DATA_FILE` environment variable to point at any JSON fixture:

```bash
# Locally
DATA_FILE=/path/to/custom.json uvicorn main:app

# Docker — edit docker-compose.yml
DATA_FILE=/app/custom.json
```

Also update the volume mount in `docker-compose.yml` to point at your file.

### Custom search keywords
The `/recipes/match` endpoint defaults to `Potato,Veggie,Mushroom`.

**Override for the whole server** via env var:
```bash
SEARCH_KEYWORDS=Chicken,Pasta uvicorn main:app
```

**Override per request** via query parameter — no restart needed:
```
GET /recipes/match?keywords=Chicken,Pasta
```

---

## Running Tests

```bash
pytest test_service.py -v
```

---

## Project Structure

```
├── main.py          # FastAPI app and route definitions
├── service.py       # Business logic — all stats functions
├── models.py        # Pydantic response models
├── test_service.py  # pytest tests for service functions
├── conftest.py      # pytest path configuration
├── data.json        # Sample data fixture
├── Dockerfile       # Container build instructions
└── docker-compose.yml  # One-command run configuration
```

---

## Decisions and Tradeoffs

**Why FastAPI?**  
Automatic request validation via Pydantic, interactive docs at `/docs` out of the box, and fast to write. Well suited for a data-serving API.

**Why load data once at startup?**  
Reading and parsing the JSON file on every request would be unnecessary disk I/O. Loading once into memory at startup means all requests are served from a fast in-memory list.

**Why separate `service.py` from `main.py`?**  
`service.py` contains pure Python functions with no HTTP knowledge. This means they can be tested directly with pytest without starting a server — faster, simpler tests.

**Why env var for the data file?**  
A file upload endpoint would require managing state and error recovery. An env var + container restart is simpler, secure, and standard practice for configurable services.

**Why env var + query param for keywords?**  
The env var satisfies the non-functional requirement for configurability. The query param makes it testable directly from `/docs` without restarting the server — better experience for the reviewer.
