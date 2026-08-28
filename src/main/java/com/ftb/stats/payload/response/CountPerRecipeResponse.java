package com.ftb.stats.payload.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/** Response wrapper for recipe delivery counts. */
public record CountPerRecipeResponse(@JsonProperty("count_per_recipe") List<RecipeCount> countPerRecipe) {}
