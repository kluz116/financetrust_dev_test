import os
import json
from contextlib import asynccontextmanager
from fastapi import FastAPI
from models import RecipeCount, BusiestPostcode
from service import count_unique_recipes, count_per_recipe, busiest_postcode, match_by_name

# ---------------------------------------------------------------------------
# Configuration via environment variables
# ---------------------------------------------------------------------------

# Path to the JSON data fixture — defaults to data.json in the current directory
DATA_FILE = os.getenv("DATA_FILE", "data.json")

# Default keywords for the match endpoint — can be overridden per request via query param
DEFAULT_KEYWORDS = os.getenv("SEARCH_KEYWORDS", "Potato,Veggie,Mushroom")

# Holds the loaded delivery records — filled once at startup
app_state = {"data": []}


# ---------------------------------------------------------------------------
# Startup: load data once into memory
# ---------------------------------------------------------------------------

@asynccontextmanager
async def lifespan(app: FastAPI):
    """Runs once at startup. Loads the JSON fixture into memory."""
    if not os.path.exists(DATA_FILE):
        raise FileNotFoundError(
            f"Data file not found: '{DATA_FILE}'. "
            f"Set the DATA_FILE environment variable to the correct path."
        )

    with open(DATA_FILE, "r", encoding="utf-8") as f:
        app_state["data"] = json.load(f)

    print(f"Loaded {len(app_state['data'])} records from '{DATA_FILE}'")
    yield


# ---------------------------------------------------------------------------
# App
# ---------------------------------------------------------------------------

app = FastAPI(
    title="Small Stats API",
    description="Delivery recipe statistics API",
    version="1.0.0",
    lifespan=lifespan,
)


# ---------------------------------------------------------------------------
# Endpoints
# ---------------------------------------------------------------------------

@app.get("/health")
def health_check():
    """Confirms the server is running and shows how many records are loaded."""
    return {"status": "ok", "record_count": len(app_state["data"])}


@app.get("/recipes/unique-count")
def unique_recipe_count():
    """Returns the number of unique recipe names in the dataset."""
    return {"unique_recipe_count": count_unique_recipes(app_state["data"])}


@app.get("/recipes/count-per-recipe")
def recipe_count_per_recipe():
    """Returns each unique recipe and how many times it was delivered, sorted alphabetically."""
    return {"count_per_recipe": count_per_recipe(app_state["data"])}


@app.get("/postcodes/busiest")
def get_busiest_postcode():
    """Returns the postcode that received the most deliveries."""
    result = busiest_postcode(app_state["data"])
    return {"busiest_postcode": result}


@app.get("/recipes/match")
def match_recipes(keywords: str = DEFAULT_KEYWORDS):
    """
    Returns recipe names containing any of the given keywords.
    Keywords are comma-separated. Defaults to Potato,Veggie,Mushroom.
    Can be overridden per request: /recipes/match?keywords=Chicken,Pasta
    """
    keyword_list = [k.strip() for k in keywords.split(",")]
    return {"match_by_name": match_by_name(app_state["data"], keyword_list)}
