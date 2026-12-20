package com.auctionhub.day28.product.dto;

import jakarta.validation.constraints.DecimalMin;

import java.math.BigDecimal;

/**
 * Partial update DTO for educational AuctionHub Product resources.
 */
public record ProductPatchRequest(
        String name,
        String description,
        @DecimalMin(value = "1.00", message = "Starting price must be at least 1.00") BigDecimal startingPrice,
        String category,
        String status
) {
}
