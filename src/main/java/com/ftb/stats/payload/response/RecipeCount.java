package com.ftb.stats.payload.response;

/** One entry of {@code count_per_recipe}. */
public record RecipeCount(String recipe, long count) {}
