import pytest
from service import count_unique_recipes, count_per_recipe, busiest_postcode, match_by_name

# ---------------------------------------------------------------------------
# Small hand-crafted dataset used across all tests.
# We control this data so we know exactly what every function should return.
# ---------------------------------------------------------------------------
SAMPLE_DATA = [
    {"postcode": "10001", "recipe": "Chicken Tacos", "delivery": "Monday 1AM - 7PM"},
    {"postcode": "10001", "recipe": "Chicken Tacos", "delivery": "Tuesday 1AM - 7PM"},
    {"postcode": "10001", "recipe": "Chicken Tacos", "delivery": "Wednesday 1AM - 7PM"},
    {"postcode": "10001", "recipe": "Veggie Burger", "delivery": "Thursday 1AM - 7PM"},
    {"postcode": "10002", "recipe": "Potato Soup", "delivery": "Friday 1AM - 7PM"},
    {"postcode": "10002", "recipe": "Mushroom Risotto", "delivery": "Saturday 1AM - 7PM"},
]


# ---------------------------------------------------------------------------
# Test 1: count_unique_recipes
# ---------------------------------------------------------------------------
def test_count_unique_recipes():
    # 4 distinct recipe names: Chicken Tacos, Veggie Burger, Potato Soup, Mushroom Risotto
    assert count_unique_recipes(SAMPLE_DATA) == 4


def test_count_unique_recipes_empty():
    # Edge case: empty dataset should return 0
    assert count_unique_recipes([]) == 0


# ---------------------------------------------------------------------------
# Test 2: count_per_recipe
# ---------------------------------------------------------------------------
def test_count_per_recipe_counts_correctly():
    result = count_per_recipe(SAMPLE_DATA)

    # Chicken Tacos appears 3 times
    chicken = next(r for r in result if r["recipe"] == "Chicken Tacos")
    assert chicken["count"] == 3

    # Veggie Burger appears 1 time
    veggie = next(r for r in result if r["recipe"] == "Veggie Burger")
    assert veggie["count"] == 1


def test_count_per_recipe_is_alphabetical():
    result = count_per_recipe(SAMPLE_DATA)
    names = [r["recipe"] for r in result]

    # The list should equal itself sorted — confirms alphabetical order
    assert names == sorted(names)


# ---------------------------------------------------------------------------
# Test 3: busiest_postcode
# ---------------------------------------------------------------------------
def test_busiest_postcode():
    result = busiest_postcode(SAMPLE_DATA)

    # 10001 appears 4 times, 10002 appears 2 times — 10001 should win
    assert result["postcode"] == "10001"
    assert result["delivery_count"] == 4


# ---------------------------------------------------------------------------
# Test 4: match_by_name
# ---------------------------------------------------------------------------
def test_match_by_name_finds_keywords():
    result = match_by_name(SAMPLE_DATA, ["Potato", "Mushroom"])

    assert "Potato Soup" in result
    assert "Mushroom Risotto" in result
    # Chicken Tacos should NOT be in the results
    assert "Chicken Tacos" not in result


def test_match_by_name_is_case_insensitive():
    # Pass keywords in lowercase — should still match "Potato Soup" and "Mushroom Risotto"
    result = match_by_name(SAMPLE_DATA, ["potato", "mushroom"])

    assert "Potato Soup" in result
    assert "Mushroom Risotto" in result


def test_match_by_name_returns_alphabetical():
    result = match_by_name(SAMPLE_DATA, ["Potato", "Mushroom"])

    # Result should be alphabetically sorted
    assert result == sorted(result)


def test_match_by_name_no_matches():
    # No recipe contains "Pizza" — should return empty list
    result = match_by_name(SAMPLE_DATA, ["Pizza"])
    assert result == []
