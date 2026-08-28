package com.ftb.stats.payload.response;

import com.fasterxml.jackson.annotation.JsonProperty;

/** Response wrapper for the busiest postcode statistic. */
public record BusiestPostcodeResponse(@JsonProperty("busiest_postcode") PostcodeCount busiestPostcode) {}
