package com.ftb.stats.controller;

import com.ftb.stats.model.Counts;
import com.ftb.stats.payload.response.BusiestPostcodeResponse;
import com.ftb.stats.payload.response.CountPerRecipeResponse;
import com.ftb.stats.payload.response.MatchByNameResponse;
import com.ftb.stats.payload.response.StatsReport;
import com.ftb.stats.payload.response.UniqueRecipeCountResponse;
import com.ftb.stats.service.StatsService;
import com.ftb.stats.util.StatsCalculator;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/stats")
@Tag(name = "Stats", description = "Recipe delivery statistics")
public class StatsController {

    private final StatsService statsService;

    public StatsController(StatsService statsService) {
        this.statsService = statsService;
    }

    @GetMapping
    @Operation(summary = "Return all four required statistics")
    public StatsReport stats(@RequestParam(name = "words", required = false) List<String> words) {
        return StatsCalculator.report(statsService.counts(), statsService.resolveWords(words));
    }

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Run all four statistics against an uploaded JSON fixture")
    public StatsReport statsForUpload(
            @RequestPart("file") MultipartFile file,
            @RequestParam(name = "words", required = false) List<String> words) {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("Uploaded fixture is empty.");
        }

        try (InputStream input = file.getInputStream()) {
            Counts counts = statsService.countsFrom(input);
            return StatsCalculator.report(counts, statsService.resolveWords(words));
        } catch (IOException e) {
            throw new IllegalArgumentException("Uploaded fixture could not be read.", e);
        }
    }

    @GetMapping("/unique-recipe-count")
    @Operation(summary = "Count unique recipe names")
    public UniqueRecipeCountResponse uniqueRecipeCount() {
        return new UniqueRecipeCountResponse(StatsCalculator.uniqueRecipeCount(statsService.counts()));
    }

    @GetMapping("/count-per-recipe")
    @Operation(summary = "Count occurrences per recipe, ordered alphabetically")
    public CountPerRecipeResponse countPerRecipe() {
        return new CountPerRecipeResponse(StatsCalculator.countPerRecipe(statsService.counts()));
    }

    @GetMapping("/busiest-postcode")
    @Operation(summary = "Find the postcode with the most deliveries")
    public BusiestPostcodeResponse busiestPostcode() {
        return new BusiestPostcodeResponse(StatsCalculator.busiestPostcode(statsService.counts()));
    }

    @GetMapping("/match-by-name")
    @Operation(summary = "Find recipe names containing the configured or supplied search words")
    public MatchByNameResponse matchByName(@RequestParam(name = "words", required = false) List<String> words) {
        List<String> resolvedWords = statsService.resolveWords(words);
        return new MatchByNameResponse(StatsCalculator.matchByName(statsService.counts(), resolvedWords));
    }
}
