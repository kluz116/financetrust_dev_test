package com.ftb.stats.util;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ftb.stats.exception.InvalidFixtureException;
import com.ftb.stats.model.Counts;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

class FixtureLoaderTest {

    private final FixtureLoader loader = new FixtureLoader(new ObjectMapper());

    @Test
    void streamsRecordsIntoCounts() {
        Counts counts = loader.load(json("""
                [
                  {"postcode":"10120","recipe":"Tex-Mex Tilapia","delivery":"Monday"},
                  {"postcode":"10120","recipe":"Creamy Dill Chicken","delivery":"Tuesday"},
                  {"postcode":"10121","recipe":"Tex-Mex Tilapia","extra":true}
                ]
                """));

        assertThat(counts.recipeCounts())
                .containsEntry("Creamy Dill Chicken", 1L)
                .containsEntry("Tex-Mex Tilapia", 2L);
        assertThat(counts.postcodeCounts())
                .containsEntry("10120", 2L)
                .containsEntry("10121", 1L);
    }

    @Test
    void trimsValuesAndSkipsBlankFields() {
        Counts counts = loader.load(json("""
                [
                  {"postcode":" 10120 ","recipe":" Tex-Mex Tilapia "},
                  {"postcode":"","recipe":"   "},
                  {"postcode":null,"recipe":null}
                ]
                """));

        assertThat(counts.recipeCounts()).containsOnlyKeys("Tex-Mex Tilapia");
        assertThat(counts.postcodeCounts()).containsOnlyKeys("10120");
    }

    @Test
    void acceptsEmptyArray() {
        Counts counts = loader.load(json("[]"));
        assertThat(counts.recipeCounts()).isEmpty();
        assertThat(counts.postcodeCounts()).isEmpty();
    }

    @Test
    void rejectsMalformedJson() {
        assertThatThrownBy(() -> loader.load(json("[{\"recipe\":\"Broken\"")))
                .isInstanceOf(InvalidFixtureException.class);
    }

    @Test
    void rejectsNonArrayRoot() {
        assertThatThrownBy(() -> loader.load(json("{\"recipe\":\"Tex-Mex Tilapia\"}")))
                .isInstanceOf(InvalidFixtureException.class)
                .hasMessageContaining("JSON array");
    }

    private static ByteArrayInputStream json(String value) {
        return new ByteArrayInputStream(value.getBytes(StandardCharsets.UTF_8));
    }
}
