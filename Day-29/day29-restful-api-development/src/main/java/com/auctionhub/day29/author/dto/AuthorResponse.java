package com.auctionhub.day29.author.dto;

/**
 * Author response DTO serialized cleanly as JSON or XML.
 */
public record AuthorResponse(
        Long id,
        String name,
        String country,
        String bio
) {
}
