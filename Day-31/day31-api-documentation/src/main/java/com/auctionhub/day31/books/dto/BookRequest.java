package com.auctionhub.day31.books.dto;

import com.auctionhub.day31.books.validation.ValidIsbn;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

@Schema(description = "Request payload for creating or replacing a book")
public record BookRequest(
        @Schema(description = "Author ID", example = "1")
        @Positive(message = "Author ID must be positive")
        Long authorId,

        @Schema(description = "Book title", example = "Domain-Driven Design")
        @NotBlank(message = "Title is required")
        @Size(min = 2, max = 150)
        String title,

        @Schema(description = "Author full name", example = "Eric Evans")
        @NotBlank(message = "Author is required")
        String author,

        @Schema(description = "Valid ISBN-10 or ISBN-13", example = "9780321125217")
        @NotBlank(message = "ISBN is required")
        @ValidIsbn
        String isbn,

        @Schema(description = "Book category", example = "Architecture")
        @NotBlank(message = "Category is required")
        String category,

        @Schema(description = "Book price in USD", example = "59.99")
        @NotNull(message = "Price is required")
        @Positive(message = "Price must be greater than zero")
        BigDecimal price,

        @Schema(description = "Year of publication", example = "2003")
        @NotNull(message = "Published year is required")
        @Min(1450)
        @Max(2100)
        Integer publishedYear
) {
}
