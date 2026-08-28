package com.ftb.stats.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/** Only the fields needed by the assignment are mapped from each JSON record. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record Delivery(String postcode, String recipe) {}
