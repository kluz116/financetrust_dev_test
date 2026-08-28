package com.ftb.stats.exception;

/** The fixture could be read but is not a JSON array of delivery records. */
public class InvalidFixtureException extends RuntimeException {
    public InvalidFixtureException(String message, Throwable cause) {
        super(message, cause);
    }

    public InvalidFixtureException(String message) {
        super(message);
    }
}
