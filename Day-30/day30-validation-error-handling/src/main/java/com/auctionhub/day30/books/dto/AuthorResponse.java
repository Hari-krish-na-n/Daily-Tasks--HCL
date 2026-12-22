package com.auctionhub.day30.books.dto;

public record AuthorResponse(
        Long id,
        String name,
        String country
) {
}
