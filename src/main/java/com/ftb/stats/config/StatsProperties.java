package com.ftb.stats.config;

import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "stats")
public record StatsProperties(String fixture, List<String> searchWords) {}
