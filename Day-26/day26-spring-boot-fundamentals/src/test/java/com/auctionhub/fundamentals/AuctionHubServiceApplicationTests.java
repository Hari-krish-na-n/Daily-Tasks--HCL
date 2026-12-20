package com.auctionhub.fundamentals;

import com.auctionhub.fundamentals.config.AuctionHubProperties;
import com.auctionhub.fundamentals.config.ConditionalFeaturesConfig.AuditBannerProvider;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuctionHubServiceApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AuctionHubProperties properties;

    @Autowired(required = false)
    private AuditBannerProvider auditBannerProvider;

    @Test
    void configurationPropertiesBindFromTestProfile() {
        assertThat(properties.getName()).isEqualTo("AuctionHub Test Service");
        assertThat(properties.getEnvironmentLabel()).isEqualTo("test");
        assertThat(properties.getMaxBidIncrement()).isEqualByComparingTo(new BigDecimal("1500.00"));
        assertThat(auditBannerProvider).isNotNull();
    }

    @Test
    void welcomeEndpointReturnsProfileSettings() throws Exception {
        mockMvc.perform(get("/api/v1/welcome"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.applicationName").value("AuctionHub Test Service"))
                .andExpect(jsonPath("$.environmentLabel").value("test"))
                .andExpect(jsonPath("$.activeProfiles[0]").value("test"))
                .andExpect(jsonPath("$.maxBidIncrement").value(1500.00));
    }

    @Test
    void actuatorHealthAndInfoEndpointsAreUp() throws Exception {
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));

        mockMvc.perform(get("/actuator/info"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.app.name").value("AuctionHub Test Service"))
                .andExpect(jsonPath("$.app.environment").value("test"));
    }

    @Test
    void featuredAuctionsEndpointReturnsDtos() throws Exception {
        mockMvc.perform(get("/api/v1/auctions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(101))
                .andExpect(jsonPath("$[0].status").value("LIVE"));
    }
}
