package com.auctionhub.day29.book.dto;

import java.math.BigDecimal;

/**
 * Book response DTO serialized cleanly as JSON or XML based on Accept header.
 */
public record BookResponse(
        Long id,
        Long authorId,
        String title,
        String author,
        String isbn,
        String category,
        BigDecimal price,
        Integer publishedYear
) {
}
