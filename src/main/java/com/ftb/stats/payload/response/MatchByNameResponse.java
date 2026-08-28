package com.ftb.stats.payload.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public record MatchByNameResponse(@JsonProperty("match_by_name") List<String> matchByName) {}
