package com.ftb.stats.util;

import com.ftb.stats.model.Counts;
import com.ftb.stats.payload.response.PostcodeCount;
import com.ftb.stats.payload.response.RecipeCount;
import com.ftb.stats.payload.response.StatsReport;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Calculates the four statistics required by the assignment. */
public final class StatsCalculator {

    private StatsCalculator() {}

    public static int uniqueRecipeCount(Counts counts) {
        return counts.recipeCounts().size();
    }

    public static List<RecipeCount> countPerRecipe(Counts counts) {
        List<RecipeCount> result = new ArrayList<>();
        counts.recipeCounts().forEach((recipe, count) -> result.add(new RecipeCount(recipe, count)));
        return result;
    }

    public static PostcodeCount busiestPostcode(Counts counts) {
        String postcode = null;
        long highestCount = 0;

        for (Map.Entry<String, Long> entry : counts.postcodeCounts().entrySet()) {
            boolean busier = entry.getValue() > highestCount;
            boolean tiedAndLowerPostcode = entry.getValue() == highestCount
                    && postcode != null
                    && entry.getKey().compareTo(postcode) < 0;

            if (postcode == null || busier || tiedAndLowerPostcode) {
                postcode = entry.getKey();
                highestCount = entry.getValue();
            }
        }

        return postcode == null ? null : new PostcodeCount(postcode, highestCount);
    }

    public static List<String> matchByName(Counts counts, Collection<String> words) {
        List<String> searchWords = normaliseWords(words);
        List<String> matches = new ArrayList<>();

        for (String recipe : counts.recipeCounts().keySet()) {
            String lowerRecipe = recipe.toLowerCase(Locale.ROOT);
            for (String word : searchWords) {
                if (lowerRecipe.contains(word)) {
                    matches.add(recipe);
                    break;
                }
            }
        }
        return matches;
    }

    public static StatsReport report(Counts counts, Collection<String> words) {
        return new StatsReport(
                uniqueRecipeCount(counts),
                countPerRecipe(counts),
                busiestPostcode(counts),
                matchByName(counts, words));
    }

    private static List<String> normaliseWords(Collection<String> words) {
        if (words == null) {
            return List.of();
        }
        return words.stream()
                .filter(word -> word != null && !word.isBlank())
                .map(word -> word.trim().toLowerCase(Locale.ROOT))
                .distinct()
                .toList();
    }
}
