package com.auctionhub.day29.product.dto;

import jakarta.validation.constraints.DecimalMin;

import java.math.BigDecimal;

public record ProductPatchRequest(
        Long categoryId,
        String name,
        String description,
        @DecimalMin(value = "1.00", message = "Starting price must be at least 1.00") BigDecimal startingPrice,
        String category,
        String status
) {
}
