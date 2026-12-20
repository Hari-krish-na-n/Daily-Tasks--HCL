package com.auctionhub.day28.book.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

import java.math.BigDecimal;

/**
 * Request DTO record for partial updates (PATCH) on a Book.
 * Any null field is treated as omitted and preserves the existing value.
 */
public record BookPatchRequest(
        String title,
        String author,
        String isbn,
        String category,
        @DecimalMin(value = "0.01", message = "Price must be greater than zero") BigDecimal price,
        @Min(value = 1450, message = "Published year must be >= 1450")
        @Max(value = 2100, message = "Published year must be <= 2100") Integer publishedYear
) {
}
