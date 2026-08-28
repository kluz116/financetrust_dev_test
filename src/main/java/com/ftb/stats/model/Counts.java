package com.ftb.stats.model;

import java.util.Collections;
import java.util.Map;
import java.util.TreeMap;

/** The recipe and postcode totals calculated from a fixture. */
public record Counts(Map<String, Long> recipeCounts, Map<String, Long> postcodeCounts) {

    public Counts {
        recipeCounts = Collections.unmodifiableNavigableMap(new TreeMap<>(recipeCounts));
        postcodeCounts = Map.copyOf(postcodeCounts);
    }
}
