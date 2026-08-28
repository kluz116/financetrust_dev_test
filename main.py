import os
import json
from contextlib import asynccontextmanager
from fastapi import FastAPI

# Read the data file path from environment variable.
# If not set, fall back to "data.json" in the current directory.
DATA_FILE = os.getenv("DATA_FILE", "data.json")

# This will hold all the delivery records once loaded at startup.
# We use a dict so we can update it inside the lifespan function.
app_state = {"data": []}


@asynccontextmanager
async def lifespan(app: FastAPI):
    """
    Runs once when the server starts.
    Loads the JSON data file into memory so all endpoints can use it.
    """
    # Check the file exists before trying to open it
    if not os.path.exists(DATA_FILE):
        raise FileNotFoundError(
            f"Data file not found: '{DATA_FILE}'. "
            f"Set the DATA_FILE environment variable to the correct path."
        )

    with open(DATA_FILE, "r", encoding="utf-8") as f:
        app_state["data"] = json.load(f)

    print(f"Loaded {len(app_state['data'])} records from '{DATA_FILE}'")

    yield  # Server runs here — everything after yield runs on shutdown


# Pass the lifespan function to the app
app = FastAPI(
    title="Small Stats API",
    description="Delivery recipe statistics API",
    version="1.0.0",
    lifespan=lifespan,
)


@app.get("/health")
def health_check():
    """Simple endpoint to confirm the server is running."""
    return {"status": "ok", "record_count": len(app_state["data"])}
