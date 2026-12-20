package com.auctionhub.day28.product.dto;

import java.math.BigDecimal;

/**
 * Response DTO record for the in-memory AuctionHub Product API.
 */
public record ProductResponse(
        Long id,
        String name,
        String description,
        BigDecimal startingPrice,
        String category,
        String status
) {
}
