package com.auctionhub.day32.books.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record BookResponse(
        Long id,
        String title,
        String author,
        String isbn,
        String category,
        BigDecimal price,
        Integer publishedYear,
        Instant createdAt,
        Instant updatedAt
) {
}
