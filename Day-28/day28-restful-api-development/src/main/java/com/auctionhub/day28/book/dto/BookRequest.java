package com.auctionhub.day28.book.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

/**
 * Request DTO record for creating (POST) or fully replacing (PUT) a Book.
 */
public record BookRequest(
        @NotBlank(message = "Title is required") String title,
        @NotBlank(message = "Author is required") String author,
        @NotBlank(message = "ISBN is required") String isbn,
        @NotBlank(message = "Category is required") String category,
        @NotNull(message = "Price is required")
        @DecimalMin(value = "0.01", message = "Price must be greater than zero") BigDecimal price,
        @NotNull(message = "Published year is required")
        @Min(value = 1450, message = "Published year must be >= 1450")
        @Max(value = 2100, message = "Published year must be <= 2100") Integer publishedYear
) {
}
