package com.auctionhub.day28.book.dto;

import java.math.BigDecimal;

/**
 * Response DTO record returned to API clients so internal storage entities are never exposed directly.
 */
public record BookResponse(
        Long id,
        String title,
        String author,
        String isbn,
        String category,
        BigDecimal price,
        Integer publishedYear
) {
}
