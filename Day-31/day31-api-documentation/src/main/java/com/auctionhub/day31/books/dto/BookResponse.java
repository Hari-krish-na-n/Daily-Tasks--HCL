package com.auctionhub.day31.books.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

@Schema(description = "Book resource representation")
public record BookResponse(
        @Schema(description = "Unique book ID", example = "101")
        Long id,
        @Schema(description = "Author ID", example = "1")
        Long authorId,
        @Schema(description = "Book title", example = "Effective Java")
        String title,
        @Schema(description = "Author name", example = "Joshua Bloch")
        String author,
        @Schema(description = "Normalized ISBN-13", example = "9780134685991")
        String isbn,
        @Schema(description = "Book category", example = "Programming")
        String category,
        @Schema(description = "Price", example = "54.99")
        BigDecimal price,
        @Schema(description = "Published year", example = "2018")
        Integer publishedYear
) {
}
