package com.ftb.stats.payload.response;

import com.fasterxml.jackson.annotation.JsonInclude;

/** Error response returned by the API exception handler. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiError(String error, String message) {}
