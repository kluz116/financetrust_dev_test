## How to Run the Application

The application is packaged with Docker and uses SQLite for data storage.

# Start the application

Build the Docker image: 
docker compose build

Start the application:
docker compose up

The container automatically performs the following steps on startup:
Applies the Django database migrations.
Imports the default data.json fixture.
Starts the Django development server.

The API will then be available at:

http://localhost:8000

The default fixture is imported automatically when the container starts.

Importing another dataset

Additional JSON datasets can be imported using the Django management command:

docker compose run --rm web python manage.py import_data data2.json

Replace data2.json with the path to the desired JSON fixture.

Each imported fixture is assigned its own Dataset UUID, allowing data from different imports to be queried independently using the dataset query parameter.

For example:

/api/recipes/count/?dataset=<dataset-uuid>

When no dataset is specified, the API operates across all imported datasets.

Stopping the application

Stop the running application with:

Ctrl + C

or:

docker compose down

The SQLite database is stored in a Docker volume so that imported data is retained when the application container is stopped and recreated.
## Engineering Decisions & Assumptions
# Technology

The application uses Django and Django REST Framework with SQLite. Django provides the ORM, migrations, management commands, while DRF provides the HTTP API layer.

SQLite was selected because the assignment is a small data-processing API and does not require a separate database service. This keeps both local development and Docker setup simple.

# Data storage

Imported JSON records are stored in SQLite rather than being parsed on every API request. This allows the required aggregation operations to be performed by the database and avoids repeated file I/O and JSON parsing.

The database contains two models:

Dataset — identifies an imported fixture using a UUID and stores its filename.
RecipeDelivery — stores the individual records and references their dataset.

Each imported fixture creates a separate dataset. This allows multiple fixture files to coexist without mixing their records.

# Dataset selection

All API endpoints support an optional dataset query parameter.

Without the parameter, the endpoint operates on all imported datasets:

/api/recipes/count/

When supplied, only records belonging to the specified dataset are considered:

/api/recipes/count/?dataset=<dataset-uuid>
Fixture import

Custom JSON fixtures are imported using a Django management command:

python manage.py import_data <file>

The import is performed inside a database transaction so that invalid input does not result in a partially imported dataset. Records are inserted using bulk_create to reduce database operations.

# Query implementation

The statistics use database-level aggregation through the Django ORM rather than loading the entire dataset into application memory.

Recipe counts are explicitly ordered alphabetically as required.

For the busiest postcode, results are ordered by delivery count descending. If multiple postcodes have the same count, postcode ascending is used as a deterministic tie-breaker.

# Recipe search

The search endpoint accepts comma-separated custom search terms:

/api/recipes/search/?q=Potato,Veggie,Mushroom

Matching is case-insensitive and uses substring matching against recipe names. Duplicate recipe names are removed and results are returned alphabetically.

The supplied Potato, Veggie, and Mushroom terms are therefore not hard-coded; they are examples of search terms that can be supplied by the caller.

# Other considerations
postcode is stored as a string to preserve possible leading zeroes.
The delivery field is preserved as supplied but is not parsed because none of the required statistics depend on its contents.
No authentication is implemented because it is outside the assignment requirements.
If no records exist, the busiest-postcode endpoint returns busiest_postcode: null.
If multiple postcodes have the same highest delivery count, the lexicographically smallest postcode is returned.
Scope

The implementation intentionally avoids additional infrastructure and abstractions that are not required by the assignment. The goal is to provide a small, readable, testable API that satisfies the stated requirements and can be run consistently using Docker.