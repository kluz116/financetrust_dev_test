package com.ftb.stats.util;

import static org.assertj.core.api.Assertions.assertThat;

import com.ftb.stats.model.Counts;
import com.ftb.stats.payload.response.PostcodeCount;
import com.ftb.stats.payload.response.RecipeCount;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class StatsCalculatorTest {

    private final Counts counts = new Counts(
            Map.of(
                    "Tex-Mex Tilapia", 2L,
                    "Mediterranean Baked Veggies", 1L,
                    "Mushroom Risotto", 1L),
            Map.of("10120", 3L, "10121", 1L));

    @Test
    void countsUniqueRecipes() {
        assertThat(StatsCalculator.uniqueRecipeCount(counts)).isEqualTo(3);
    }

    @Test
    void countsRecipesAlphabetically() {
        assertThat(StatsCalculator.countPerRecipe(counts))
                .containsExactly(
                        new RecipeCount("Mediterranean Baked Veggies", 1),
                        new RecipeCount("Mushroom Risotto", 1),
                        new RecipeCount("Tex-Mex Tilapia", 2));
    }

    @Test
    void findsBusiestPostcode() {
        assertThat(StatsCalculator.busiestPostcode(counts))
                .isEqualTo(new PostcodeCount("10120", 3));
    }

    @Test
    void matchesRecipeNamesCaseInsensitively() {
        assertThat(StatsCalculator.matchByName(counts, List.of("veggie", "MUSHROOM")))
                .containsExactly("Mediterranean Baked Veggies", "Mushroom Risotto");
    }

    @Test
    void handlesEmptyCounts() {
        Counts empty = new Counts(Map.of(), Map.of());
        assertThat(StatsCalculator.uniqueRecipeCount(empty)).isZero();
        assertThat(StatsCalculator.countPerRecipe(empty)).isEmpty();
        assertThat(StatsCalculator.busiestPostcode(empty)).isNull();
        assertThat(StatsCalculator.matchByName(empty, List.of("Veggie"))).isEmpty();
    }
}
