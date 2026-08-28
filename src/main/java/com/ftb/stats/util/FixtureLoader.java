package com.ftb.stats.util;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ftb.stats.exception.InvalidFixtureException;
import com.ftb.stats.model.Counts;
import com.ftb.stats.model.Delivery;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import org.springframework.stereotype.Component;

/** Streams a JSON fixture and keeps only recipe/postcode counts in memory. */
@Component
public class FixtureLoader {

    private final ObjectMapper objectMapper;

    public FixtureLoader(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public Counts load(InputStream input) {
        Map<String, Long> recipeCounts = new HashMap<>();
        Map<String, Long> postcodeCounts = new HashMap<>();

        try (JsonParser parser = objectMapper.getFactory().createParser(input)) {
            if (parser.nextToken() != JsonToken.START_ARRAY) {
                throw new InvalidFixtureException("Fixture must be a JSON array.");
            }

            while (parser.nextToken() != JsonToken.END_ARRAY) {
                Delivery delivery = objectMapper.readValue(parser, Delivery.class);
                add(recipeCounts, delivery.recipe());
                add(postcodeCounts, delivery.postcode());
            }

            return new Counts(recipeCounts, postcodeCounts);
        } catch (JsonProcessingException e) {
            throw new InvalidFixtureException("Fixture is not valid JSON: " + e.getOriginalMessage(), e);
        } catch (IOException e) {
            throw new InvalidFixtureException("Fixture could not be read: " + e.getMessage(), e);
        }
    }

    private static void add(Map<String, Long> counts, String value) {
        if (value == null || value.isBlank()) {
            return;
        }
        counts.merge(value.trim(), 1L, Long::sum);
    }
}
