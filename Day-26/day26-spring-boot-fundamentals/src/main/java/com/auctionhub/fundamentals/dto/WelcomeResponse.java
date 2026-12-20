package com.auctionhub.fundamentals.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/**
 * Response DTO returned by the AuctionHub welcome/status endpoint.
 */
public record WelcomeResponse(
        String applicationName,
        String description,
        String environmentLabel,
        List<String> activeProfiles,
        BigDecimal maxBidIncrement,
        String auditBanner,
        Instant timestamp
) {
}
