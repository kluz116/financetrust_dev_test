package com.ftb.stats.service;

import com.ftb.stats.config.StatsProperties;
import com.ftb.stats.exception.InvalidFixtureException;
import com.ftb.stats.model.Counts;
import com.ftb.stats.util.FixtureLoader;
import jakarta.annotation.PostConstruct;
import java.io.IOException;
import java.io.InputStream;
import java.util.Collection;
import java.util.List;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Service;

/** Loads the configured fixture once at startup and reuses the calculated counts. */
@Service
public class StatsService {

    private final FixtureLoader fixtureLoader;
    private final StatsProperties properties;
    private final ResourceLoader resourceLoader;
    private Counts counts;

    public StatsService(FixtureLoader fixtureLoader, StatsProperties properties, ResourceLoader resourceLoader) {
        this.fixtureLoader = fixtureLoader;
        this.properties = properties;
        this.resourceLoader = resourceLoader;
    }

    @PostConstruct
    void loadFixture() {
        Resource resource = resourceLoader.getResource(properties.fixture());
        if (!resource.exists()) {
            throw new InvalidFixtureException("Fixture not found: " + properties.fixture());
        }

        try (InputStream input = resource.getInputStream()) {
            counts = fixtureLoader.load(input);
        } catch (IOException e) {
            throw new InvalidFixtureException("Fixture could not be read: " + properties.fixture(), e);
        }
    }

    public Counts counts() {
        return counts;
    }

    public Counts countsFrom(InputStream input) {
        return fixtureLoader.load(input);
    }

    public List<String> resolveWords(Collection<String> requested) {
        List<String> supplied = clean(requested);
        return supplied.isEmpty() ? clean(properties.searchWords()) : supplied;
    }

    private static List<String> clean(Collection<String> values) {
        if (values == null) {
            return List.of();
        }
        return values.stream()
                .filter(value -> value != null && !value.isBlank())
                .map(String::trim)
                .distinct()
                .toList();
    }
}
