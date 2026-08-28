package com.ftb.stats.payload.response;

import com.fasterxml.jackson.annotation.JsonProperty;

/** Response wrapper for the unique recipe count. */
public record UniqueRecipeCountResponse(@JsonProperty("unique_recipe_count") int uniqueRecipeCount) {}
