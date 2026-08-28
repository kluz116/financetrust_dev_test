package com.ftb.stats;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class StatsApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void returnsCombinedStats() throws Exception {
        mockMvc.perform(get("/api/stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.unique_recipe_count").value(30))
                .andExpect(jsonPath("$.count_per_recipe").isArray())
                .andExpect(jsonPath("$.busiest_postcode.postcode").value("10216"))
                .andExpect(jsonPath("$.busiest_postcode.delivery_count").value(5))
                .andExpect(jsonPath("$.match_by_name").isArray());
    }

    @Test
    void exposesEachRequiredStatistic() throws Exception {
        mockMvc.perform(get("/api/stats/unique-recipe-count"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.unique_recipe_count").value(30));

        mockMvc.perform(get("/api/stats/count-per-recipe"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.count_per_recipe[0].recipe").value("Cajun-Spiced Pulled Pork"));

        mockMvc.perform(get("/api/stats/busiest-postcode"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.busiest_postcode.postcode").value("10216"));
    }

    @Test
    void supportsCustomSearchWords() throws Exception {
        mockMvc.perform(get("/api/stats/match-by-name").param("words", "chicken"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.match_by_name[0]").value("Cheesy Chicken Enchilada Bake"));
    }

    @Test
    void supportsUploadedFixture() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "custom.json",
                MediaType.APPLICATION_JSON_VALUE,
                """
                [
                  {"postcode":"40001","recipe":"Mushroom Toast"},
                  {"postcode":"40001","recipe":"Beef Chilli"}
                ]
                """.getBytes(StandardCharsets.UTF_8));

        mockMvc.perform(multipart("/api/stats/upload").file(file))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.unique_recipe_count").value(2))
                .andExpect(jsonPath("$.busiest_postcode.postcode").value("40001"))
                .andExpect(jsonPath("$.match_by_name[0]").value("Mushroom Toast"));
    }

    @Test
    void rejectsMalformedUpload() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "broken.json",
                MediaType.APPLICATION_JSON_VALUE,
                "[{\"recipe\":\"Broken\"".getBytes(StandardCharsets.UTF_8));

        mockMvc.perform(multipart("/api/stats/upload").file(file))
                .andExpect(status().isBadRequest());
    }
}
