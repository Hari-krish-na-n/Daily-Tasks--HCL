package com.auctionhub.day30.books.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record BookResponse(
        Long id,
        Long authorId,
        String title,
        String author,
        String isbn,
        String category,
        BigDecimal price,
        Integer publishedYear,
        String publisherEmail,
        LocalDate promotionEndDate
) {
}
