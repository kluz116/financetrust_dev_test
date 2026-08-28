package com.ftb.stats.payload.response;

import com.fasterxml.jackson.annotation.JsonProperty;

/** Shape of {@code busiest_postcode}. */
public record PostcodeCount(
        @JsonProperty("postcode") String postcode,
        @JsonProperty("delivery_count") long deliveryCount) {}
