package com.auctionhub.day28;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class Day28RestApiTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void booksGetSearchAndFilterEndpointsWork() throws Exception {
        mockMvc.perform(get("/api/v1/books"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1));

        mockMvc.perform(get("/api/v1/books/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Modern Java Architecture"));

        mockMvc.perform(get("/api/v1/books/search").param("title", "Spring"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].title").value("Spring Boot Microservices Lab"));

        mockMvc.perform(get("/api/v1/books").param("category", "Programming"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].category").value("Programming"));
    }

    @Test
    void booksFullCrudLifecycleReturnsExpectedStatusesAndLocation() throws Exception {
        String createJson = """
                {
                  "title": "Distributed API Patterns",
                  "author": "Rohan Kulkarni",
                  "isbn": "978-0-1000-0099-9",
                  "category": "Architecture",
                  "price": 825.00,
                  "publishedYear": 2025
                }
                """;

        MvcResult createResult = mockMvc.perform(post("/api/v1/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createJson))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString("/api/v1/books/")))
                .andExpect(jsonPath("$.title").value("Distributed API Patterns"))
                .andReturn();

        JsonNode createdNode = objectMapper.readTree(createResult.getResponse().getContentAsString());
        long createdId = createdNode.get("id").asLong();

        String replaceJson = """
                {
                  "title": "Distributed API Patterns 2nd Ed",
                  "author": "Rohan Kulkarni",
                  "isbn": "978-0-1000-0099-9",
                  "category": "Architecture",
                  "price": 900.00,
                  "publishedYear": 2026
                }
                """;

        mockMvc.perform(put("/api/v1/books/" + createdId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(replaceJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Distributed API Patterns 2nd Ed"))
                .andExpect(jsonPath("$.price").value(900.00));

        mockMvc.perform(patch("/api/v1/books/" + createdId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"price\": 450.00}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.price").value(450.00))
                .andExpect(jsonPath("$.title").value("Distributed API Patterns 2nd Ed"));

        mockMvc.perform(delete("/api/v1/books/" + createdId))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/books/" + createdId))
                .andExpect(status().isNotFound());
    }

    @Test
    void auctionHubProductApiSupportsCrudAndFiltering() throws Exception {
        mockMvc.perform(get("/api/v1/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Vintage Brass Chronometer"));

        String createProduct = """
                {
                  "name": "Antique Compass Box",
                  "description": "Engraved maritime brass compass in teak box",
                  "startingPrice": 18500.00,
                  "category": "Collectibles",
                  "status": "SUBMITTED"
                }
                """;

        MvcResult result = mockMvc.perform(post("/api/v1/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createProduct))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString("/api/v1/products/")))
                .andReturn();

        long id = objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(patch("/api/v1/products/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\": \"APPROVED\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APPROVED"))
                .andExpect(jsonPath("$.name").value("Antique Compass Box"));

        mockMvc.perform(delete("/api/v1/products/" + id))
                .andExpect(status().isNoContent());
    }
}
