# Small Stats API

Spring Boot implementation of the Finance Trust Bank developer assessment.

The API reads the supplied JSON delivery fixture and provides the four required statistics as HTTP endpoints.

## Run with Docker

```bash
./setup.sh
./run.sh
```

Windows PowerShell:

```powershell
.\setup.ps1
.\run.ps1
```

The API runs on:

```text
http://localhost:8585
```

Swagger UI is available at:

```text
http://localhost:8585/swagger-ui.html
```

Swagger can be used to inspect and test all endpoints without writing curl commands.

## Endpoints

| Requirement | Endpoint |
| --- | --- |
| All four statistics | `GET /api/stats` |
| Unique recipe count | `GET /api/stats/unique-recipe-count` |
| Count per recipe | `GET /api/stats/count-per-recipe` |
| Busiest postcode | `GET /api/stats/busiest-postcode` |
| Match recipes by name | `GET /api/stats/match-by-name` |
| Run all statistics on an uploaded fixture | `POST /api/stats/upload` |

Example:

```bash
curl http://localhost:8585/api/stats
```

Custom search words can be supplied as a query parameter:

```bash
curl "http://localhost:8585/api/stats/match-by-name?words=Chicken"
curl "http://localhost:8585/api/stats/match-by-name?words=Potato,Veggie,Mushroom"
```

If no words are supplied, the default search words are:

```text
Potato, Veggie, Mushroom
```

## Custom fixture input

There are two supported approaches.

### 1. Upload a fixture

Use Swagger or:

```bash
curl -F "file=@your-data.json" http://localhost:8585/api/stats/upload
```

The uploaded file is processed once and the response contains all four required statistics.

### 2. Use a different default fixture

For a large fixture that will be queried through several endpoints, place the file in `fixtures/` and start the container with it as the configured fixture:

```bash
cp your-data.json fixtures/
FIXTURE_PATH=file:/app/fixtures/your-data.json docker compose up --build
```

When running locally:

```bash
FIXTURE_PATH=file:/absolute/path/to/your-data.json ./run.sh --local
```

The configured fixture is processed once when the application starts. The calculated recipe and postcode counts are then reused by all GET endpoints.

## Large-file handling

The fixture is read with Jackson's streaming parser. Records are processed one at a time rather than loading the complete JSON array into a Java `List`.

Only two frequency maps are retained in memory:

- recipe name -> occurrence count
- postcode -> delivery count

For `n` delivery records, the main counting pass is O(n). Recipe names are sorted after counting so the required alphabetical output is deterministic.

Memory use depends mainly on the number of distinct recipe names and postcodes rather than the total number of records.

## Configuration

| Environment variable | Default | Purpose |
| --- | --- | --- |
| `FIXTURE_PATH` | `classpath:data.json` | Fixture processed by the GET endpoints |
| `SEARCH_WORDS` | `Potato,Veggie,Mushroom` | Default recipe-name search words |
| `MAX_FILE_SIZE` | `1GB` | Maximum multipart fixture upload size |
| `PORT` | `8585` | Application port when running locally |

## Tests

```bash
./run.sh --test
```

or:

```bash
./mvnw test
```

The tests cover the four required calculations, JSON fixture parsing, custom search words, custom fixture upload, malformed input, and the API response structure.

## Main project structure

```text
src/main/java/com/ftb/stats/
├── controller/StatsController.java
├── service/StatsService.java
├── util/FixtureLoader.java
├── util/StatsCalculator.java
├── model/Counts.java
├── model/Delivery.java
├── payload/response/
└── exception/
```

The responsibilities are deliberately small:

- `FixtureLoader` streams the JSON file and builds the counts.
- `StatsCalculator` calculates the four required results from those counts.
- `StatsService` loads the configured fixture once and handles custom search words/uploads.
- `StatsController` exposes the API and Swagger documentation.

## Assumptions

- A delivery record contributes one delivery to its postcode.
- Blank recipe names and postcodes are ignored as categories.
- Recipe-name matching is case-insensitive and uses substring matching.
- If postcodes have the same highest delivery count, the lowest postcode is returned so the result is deterministic.
- Extra JSON fields are ignored because the assessment may use different input data sets.

---

## Original assessment brief

In the given assignment we suggest you to process an automatically generated JSON file with some data and calculated some stats. Please ensure that you read, understand and follow instructions.

## Instructions

1. Folk the repository.
2. Clone.
3. Create a new branch called `<name>_ftb_dev` eg allan_musembya_ftb_dev.
4. Create a pull request from your `ftb_dev` branch to the master branch.
5. Reply to the thread when  you're done so we should start reviewing your code

## Given

Json data found in this repo.

## Functional Requirements

1. Count the number of unique recipe names.
2. Count the number of occurences for each unique recipe name (alphabetically ordered by recipe name).
3. Find the postcode with most delivered recipes.
4. List the recipe names (alphabetically ordered) that contain in their name one of the following words:
   - Potato
   - Veggie
   - Mushroom

## Non-functional Requirements

1. The application is packaged with [Docker] (important)
2. Setup scripts are provided. (Important)
3. The submission is provided web `API`. Functional requirements are presented querable endpoints. (Important)
4. It should be possible to (implementation is up to you):  
   a. provide a custom fixtures file as input  
   b. provide custom recipe names to search by (functional reqs. 4)

## Expected output

Generate a JSON file of the following format:

1.

```json5
{
  unique_recipe_count: 15,
}
```

2.

```json5
{
  count_per_recipe: [
    {
      recipe: "Mediterranean Baked Veggies",
      count: 1,
    },
    {
      recipe: "Speedy Steak Fajitas",
      count: 1,
    },
    {
      recipe: "Tex-Mex Tilapia",
      count: 3,
    },
  ],
}
```

3.

```json5
    "busiest_postcode": {
        "postcode": "10120",
        "delivery_count": 1000
    }
```

4.

```json5
    "match_by_name": [
        "Mediterranean Baked Veggies", "Speedy Steak Fajitas", "Tex-Mex Tilapia"
    ]
}
```

## Review Criteria

We expect that the assignment will not take more than 2-3 hours of work. In our judgement we rely on common sense and do not expect production ready code. We are rather interested in your problem solving skills and command of the programming language that you chose.

It worth mentioning that we will be testing your submission against different input data sets.

**General criteria from most important to less important**:

1. Functional and non-functional requirements are met.
2. Prefer application efficiency over code organization complexity.
3. Code is readable and comprehensible. Setup instructions and run instructions are provided.
4. Tests showcased are a plus (_no need to cover everything_).
5. Supporting notes on taken decisions and further clarifications are welcome.
