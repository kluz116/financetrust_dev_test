package com.ftb.stats.payload.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/**
 * The combined document. Key names, nesting and ordering follow the "Expected output" section of
 * the assignment README; every value is computed from the fixture that was actually loaded.
 *
 * <p>{@code busiest_postcode} is null when the fixture holds no records.
 */
public record StatsReport(
        @JsonProperty("unique_recipe_count") int uniqueRecipeCount,
        @JsonProperty("count_per_recipe") List<RecipeCount> countPerRecipe,
        @JsonProperty("busiest_postcode") PostcodeCount busiestPostcode,
        @JsonProperty("match_by_name") List<String> matchByName) {}
