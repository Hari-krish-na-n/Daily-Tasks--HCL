package com.auctionhub.fundamentals.dto;

import java.math.BigDecimal;
import java.util.List;

/**
 * DTO exposing bound @ConfigurationProperties values for profile verification.
 */
public record AuctionSettingsResponse(
        String name,
        String description,
        BigDecimal maxBidIncrement,
        String environmentLabel,
        boolean auditEnabled,
        List<String> activeProfiles
) {
}
