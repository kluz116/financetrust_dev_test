# Small Stats API

A small Express + TypeScript API that reads a JSON fixtures file containing recipe deliveries and exposes endpoints for computing basic statistics: unique recipe counts, per-recipe counts, busiest postcode, and keyword-based recipe name matching.

## Tech Stack

- Node.js 20
- TypeScript
- Express 5
- `tsx` for development and hot-reload
- Vitest for testing
- Swagger (OpenAPI) for interactive API documentation
- Docker / Docker Compose

## Setup & Run

### Prerequisites

- Docker
- Docker Compose

### Quick Start

```bash
./setup.sh --start
```

This copies `.env.example` to `.env`, builds the Docker image, and starts the server.

### Manual Setup

```bash
cp .env.example .env
docker-compose build
docker-compose up
```

The API will be available at:

```text
http://localhost:3000
```

The host port is configurable through `.env` / `docker-compose.yml`. The application listens on port `3000` inside the container.

### Stop

```bash
docker-compose down
```

## API Documentation

Interactive Swagger API documentation is available at:

```text
http://localhost:3000/docs
```

![Swagger UI](./screenshots/swagger.png)

Use **Try it out** on any endpoint to execute requests directly from the browser, including requests with custom `file` and `words` query parameters.

## Endpoints

| Endpoint                      | Description                                        |
| ----------------------------- | -------------------------------------------------- |
| `GET /stats/unique-count`     | Count of unique recipe names                       |
| `GET /stats/count-per-recipe` | Occurrence count per recipe, alphabetically sorted |
| `GET /stats/busiest-postcode` | Postcode with the most delivered recipes           |
| `GET /stats/match-by-name`    | Recipe names matching the configured keywords      |

### Query Parameters — All Endpoints

#### `file`

Optional path to a custom fixtures JSON file available to the application.

Example:

```text
?file=./custom.json
```

If omitted, the application uses the `DATA_FILE` value configured in `.env`.

### Query Parameters — `/stats/match-by-name`

#### `words`

Optional comma-separated list of keywords to search for in recipe names.

Example:

```text
?words=Veggie,Cheese
```

Matching is case-insensitive.

If omitted, the default keywords are:

```text
Potato,Veggie,Mushroom
```

## Example Requests

### Unique recipe count

```bash
curl http://localhost:3000/stats/unique-count
```

### Count per recipe

```bash
curl http://localhost:3000/stats/count-per-recipe
```

### Busiest postcode

```bash
curl http://localhost:3000/stats/busiest-postcode
```

### Search recipe names

```bash
curl "http://localhost:3000/stats/match-by-name?words=Potato,Chicken"
```

### Use a custom fixture file

```bash
curl "http://localhost:3000/stats/unique-count?file=./custom.json"
```

## Running Tests

```bash
npm run test
```

Tests cover the core service functions in `recipe.service.ts` using in-memory fixtures, including:

- Unique recipe count
- Per-recipe occurrence counts
- Busiest postcode
- Keyword-based recipe matching
- Custom fixture file loading

## Assumptions & Design Decisions

- **Fresh read per request:** The fixtures file is read from disk on every request rather than cached at application startup. This keeps the `file` query parameter genuinely dynamic, allowing different fixture files to be used without restarting the server. Given the size of the input data, the performance cost is negligible.

- **Custom fixtures and keywords via query parameters:** Both the fixtures file and search keywords can be overridden at request time using `file` and `words`. This satisfies the requirement to support different input data sets without requiring code changes or an application restart.

- **Case-insensitive substring matching:** `match-by-name` performs case-insensitive substring matching. For example, the keyword `veggie` matches `Grilled Cheese and Veggie Jumble` regardless of casing.

- **Alphabetical sorting:** Recipe names are sorted alphabetically for both `count-per-recipe` and `match-by-name`. `localeCompare` is used to provide appropriate ordering for names containing accented characters.

- **No persistent database:** The assignment provides JSON fixture data as its input source, so a database is unnecessary for this application.

## Technical Assumptions (Implementation Details)

- **Recipe identity is the `recipe` field's exact string value.** Two entries are considered the same recipe only if their `recipe` strings match exactly. No fuzzy matching or normalization (e.g. trimming whitespace, correcting typos) is applied. The sample data contains at least one apparent typo (`"One-Pan Orzo Italianxxx"`), which is treated as a distinct recipe from `"One-Pan Orzo Italiano"` rather than corrected.

- **Busiest postcode counts each fixture row as one delivery**, regardless of the `recipe` or `delivery` window values — i.e. it is a count of records per postcode, not a count of distinct recipes per postcode. If two rows share a postcode but have different recipes, both count toward that postcode's total.

- **Ties in busiest postcode resolve to the first postcode encountered** in the fixtures file, using first-seen order via `Map` iteration.

- **`match-by-name` matches against unique recipe names, not raw rows.** If a recipe name appears in 50 delivery records, it appears once in the `match_by_name` output, since the requirement asks for recipe _names_, not occurrences.

- **`words` query parameter parsing is comma-delimited with no escaping support.** A keyword containing a literal comma isn't supported, since none of the sample recipe names contain commas.
