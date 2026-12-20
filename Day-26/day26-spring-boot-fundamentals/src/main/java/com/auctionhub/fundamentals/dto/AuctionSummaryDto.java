package com.auctionhub.fundamentals.dto;

import java.math.BigDecimal;

/**
 * DTO representing an auction summary item without exposing entity internals directly.
 */
public record AuctionSummaryDto(
        Long id,
        String title,
        String category,
        BigDecimal currentBid,
        String status
) {
}
