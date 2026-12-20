package com.auctionhub.day29.product.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record ProductRequest(
        Long categoryId,
        @NotBlank(message = "Product name is required") String name,
        @NotBlank(message = "Description is required") String description,
        @NotNull(message = "Starting price is required")
        @DecimalMin(value = "1.00", message = "Starting price must be at least 1.00") BigDecimal startingPrice,
        @NotBlank(message = "Category is required") String category,
        @NotBlank(message = "Status is required") String status
) {
}
