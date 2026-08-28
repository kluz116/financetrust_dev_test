from collections import Counter


def count_unique_recipes(data: list) -> int:
    """
    Returns the number of unique recipe names in the dataset.
    A set is used because it automatically removes duplicates.
    """
    return len({record["recipe"] for record in data})


def count_per_recipe(data: list) -> list:
    """
    Returns a list of { recipe, count } dicts sorted alphabetically by recipe name.
    Counter counts occurrences of each recipe name in one pass.
    """
    counts = Counter(record["recipe"] for record in data)

    # Sort alphabetically by recipe name before returning
    return [
        {"recipe": recipe, "count": count}
        for recipe, count in sorted(counts.items())
    ]


def busiest_postcode(data: list) -> dict:
    """
    Returns the postcode with the highest number of deliveries.
    most_common(1) returns a list with one tuple: [(postcode, count)]
    """
    counts = Counter(record["postcode"] for record in data)
    postcode, delivery_count = counts.most_common(1)[0]

    return {"postcode": postcode, "delivery_count": delivery_count}


def match_by_name(data: list, keywords: list) -> list:
    """
    Returns recipe names (alphabetically sorted, no duplicates) that contain
    at least one of the given keywords. Matching is case-insensitive.
    """
    keywords_lower = [k.lower() for k in keywords]

    matched = {
        record["recipe"]
        for record in data
        if any(keyword in record["recipe"].lower() for keyword in keywords_lower)
    }

    return sorted(matched)
