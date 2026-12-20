package com.auctionhub.day29;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class Day29RestApiTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void contentNegotiationSupportsJsonAndXmlAndRejectsUnsupportedMediaTypes() throws Exception {
        mockMvc.perform(get("/api/v1/books/1").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.title").value("Modern Java Architecture"));

        mockMvc.perform(get("/api/v1/books/1").accept(MediaType.APPLICATION_XML))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_XML))
                .andExpect(content().string(containsString("<title>Modern Java Architecture</title>")));

        // Unsupported Accept header -> 406 Not Acceptable
        mockMvc.perform(get("/api/v1/books/1").accept(MediaType.TEXT_PLAIN))
                .andExpect(status().isNotAcceptable());

        // Unsupported Content-Type -> 415 Unsupported Media Type
        mockMvc.perform(post("/api/v1/books")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("plain text payload"))
                .andExpect(status().isUnsupportedMediaType());
    }

    @Test
    void patchUpdatesOnlySuppliedFieldsAndPreservesOthers() throws Exception {
        mockMvc.perform(patch("/api/v1/books/2")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content("{\"price\": 450.00}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.price").value(450.00))
                .andExpect(jsonPath("$.title").value("Spring Boot Microservices Lab"))
                .andExpect(jsonPath("$.author").value("Karthik Menon"))
                .andExpect(jsonPath("$.publishedYear").value(2025));

        mockMvc.perform(patch("/api/v1/products/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content("{\"status\": \"LIVE\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("LIVE"))
                .andExpect(jsonPath("$.name").value("Vintage Brass Chronometer"));
    }

    @Test
    void nestedAuthorAndCategoryEndpointsValidateOwnershipAndReturn404WhenMissing() throws Exception {
        mockMvc.perform(get("/api/v1/authors/1/books").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));

        mockMvc.perform(get("/api/v1/authors/1/books/1").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));

        // Book 2 belongs to Author 2, not Author 1 -> 404 Not Found
        mockMvc.perform(get("/api/v1/authors/1/books/2").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());

        // Missing author -> 404 Not Found
        mockMvc.perform(get("/api/v1/authors/999/books").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());

        // Nested category -> products
        mockMvc.perform(get("/api/v1/categories/1/products").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));

        mockMvc.perform(get("/api/v1/categories/999/products").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }
}
