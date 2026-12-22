package com.auctionhub.day30;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;

import static org.hamcrest.Matchers.hasKey;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class AuctionHubValidationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void sellerRegistrationValidatesFields() throws Exception {
        String valid = """
                {
                  "username": "ravi_seller",
                  "email": "ravi@auctionhub.com",
                  "storeName": "Ravi Electronics",
                  "phone": "9876543210"
                }
                """;
        mockMvc.perform(post("/api/v1/auctionhub/sellers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(valid))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("REGISTERED"));

        String invalid = """
                {
                  "username": "ab",
                  "email": "bad-email",
                  "storeName": "",
                  "phone": "123"
                }
                """;
        mockMvc.perform(post("/api/v1/auctionhub/sellers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalid))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors", hasKey("username")))
                .andExpect(jsonPath("$.errors", hasKey("email")))
                .andExpect(jsonPath("$.errors", hasKey("phone")));
    }

    @Test
    void auctionScheduleValidatesSevenDayAdvanceRule() throws Exception {
        LocalDateTime validStart = LocalDateTime.now().plusDays(8).withNano(0);
        LocalDateTime validEnd = validStart.plusHours(24);
        String validJson = String.format("""
                {
                  "productId": 1001,
                  "startTime": "%s",
                  "endTime": "%s"
                }
                """, validStart, validEnd);

        mockMvc.perform(post("/api/v1/auctionhub/auctions/schedule")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("SCHEDULED"));

        LocalDateTime tooSoon = LocalDateTime.now().plusDays(2).withNano(0);
        String invalidJson = String.format("""
                {
                  "productId": 1001,
                  "startTime": "%s",
                  "endTime": "%s"
                }
                """, tooSoon, tooSoon.plusHours(24));

        mockMvc.perform(post("/api/v1/auctionhub/auctions/schedule")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors", hasKey("startTime")));
    }

    @Test
    void productSubmissionRejectsReserveBelowStartingPrice() throws Exception {
        String payload = """
                {
                  "sellerId": 101,
                  "productName": "Vintage Watch",
                  "category": "Collectibles",
                  "startingPrice": 5000,
                  "reservePrice": 3000
                }
                """;
        mockMvc.perform(post("/api/v1/auctionhub/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Reserve price must not be below starting price"));
    }
}
