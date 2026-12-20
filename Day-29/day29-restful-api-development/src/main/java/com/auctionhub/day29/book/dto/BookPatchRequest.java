package com.auctionhub.day29.book.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

import java.math.BigDecimal;

/**
 * Partial update DTO for PATCH /api/v1/books/{id}.
 * Null or omitted fields retain their existing stored values.
 */
public record BookPatchRequest(
        Long authorId,
        String title,
        String author,
        String isbn,
        String category,
        @DecimalMin(value = "0.01", message = "Price must be greater than zero") BigDecimal price,
        @Min(value = 1450, message = "Published year must be >= 1450")
        @Max(value = 2100, message = "Published year must be <= 2100") Integer publishedYear
) {
}
