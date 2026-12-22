package com.auctionhub.day31.books.dto;

import com.auctionhub.day31.books.validation.ValidIsbn;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

@Schema(description = "Partial update payload for PATCH /api/v1/books/{id}")
public record BookPatchRequest(
        @Schema(description = "Updated author ID", example = "1")
        @Positive
        Long authorId,

        @Schema(description = "Updated title", example = "Effective Java (3rd Edition)")
        @Size(min = 2, max = 150)
        String title,

        @Schema(description = "Updated author name", example = "Joshua Bloch")
        String author,

        @Schema(description = "Updated ISBN-10 or ISBN-13", example = "9780134685991")
        @ValidIsbn
        String isbn,

        @Schema(description = "Updated category", example = "Java")
        String category,

        @Schema(description = "Updated price", example = "52.99")
        @Positive
        BigDecimal price,

        @Schema(description = "Updated published year", example = "2018")
        @Min(1450)
        @Max(2100)
        Integer publishedYear
) {
}
