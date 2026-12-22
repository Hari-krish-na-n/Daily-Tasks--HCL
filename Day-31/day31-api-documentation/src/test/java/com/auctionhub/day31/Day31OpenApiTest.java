package com.auctionhub.day31;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.hamcrest.Matchers.hasKey;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class Day31OpenApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void openApiJsonContainsAllBooksAndAuctionHubEndpointsAndExportsSpec() throws Exception {
        MvcResult result = mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.info.title").value("Books Management API"))
                .andExpect(jsonPath("$.info.version").value("1.0"))
                .andExpect(jsonPath("$.components.securitySchemes", hasKey("bearerAuth")))
                .andExpect(jsonPath("$.paths", hasKey("/api/v1/books")))
                .andExpect(jsonPath("$.paths", hasKey("/api/v1/books/{id}")))
                .andExpect(jsonPath("$.paths", hasKey("/api/v1/books/search")))
                .andExpect(jsonPath("$.paths", hasKey("/api/v1/authors/{authorId}/books")))
                .andExpect(jsonPath("$.paths", hasKey("/api/v1/auctionhub/auth/register")))
                .andExpect(jsonPath("$.paths", hasKey("/api/v1/auctionhub/auth/login")))
                .andExpect(jsonPath("$.paths", hasKey("/api/v1/auctionhub/products")))
                .andExpect(jsonPath("$.paths", hasKey("/api/v1/auctionhub/admin/products/{id}/review")))
                .andExpect(jsonPath("$.paths", hasKey("/api/v1/auctionhub/auctions/schedule")))
                .andExpect(jsonPath("$.paths", hasKey("/api/v1/auctionhub/bids")))
                .andExpect(jsonPath("$.paths", hasKey("/api/v1/auctionhub/auctions/{id}/results")))
                .andExpect(jsonPath("$.paths", hasKey("/api/v1/auctionhub/payments")))
                .andReturn();

        String openApiJson = result.getResponse().getContentAsString();
        Path outputPath = Path.of("docs", "openapi.json");
        Files.createDirectories(outputPath.getParent());
        Files.writeString(outputPath, openApiJson);
    }

    @Test
    void swaggerUiEndpointIsAccessible() throws Exception {
        mockMvc.perform(get("/swagger-ui/index.html"))
                .andExpect(status().isOk());
    }
}
