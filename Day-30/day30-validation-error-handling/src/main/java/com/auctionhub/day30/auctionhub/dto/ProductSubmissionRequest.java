package com.auctionhub.day30.auctionhub.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record ProductSubmissionRequest(
        @NotNull(message = "Seller ID is required")
        @Positive(message = "Seller ID must be positive")
        Long sellerId,

        @NotBlank(message = "Product name is required")
        @Size(min = 3, max = 120, message = "Product name must be between 3 and 120 characters")
        String productName,

        @NotBlank(message = "Category is required")
        String category,

        @NotNull(message = "Starting price is required")
        @Positive(message = "Starting price must be positive")
        BigDecimal startingPrice,

        @NotNull(message = "Reserve price is required")
        @Positive(message = "Reserve price must be positive")
        BigDecimal reservePrice,

        @Size(max = 500, message = "Description must not exceed 500 characters")
        String description
) {
}
