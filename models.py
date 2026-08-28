from pydantic import BaseModel
from typing import List


class RecipeCount(BaseModel):
    """Represents one recipe and how many times it was delivered."""
    recipe: str
    count: int


class BusiestPostcode(BaseModel):
    """Represents the postcode with the most deliveries."""
    postcode: str
    delivery_count: int
