package com.auctionhub.day31.books.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Author resource representation")
public record AuthorResponse(
        @Schema(description = "Author ID", example = "1") Long id,
        @Schema(description = "Author name", example = "Joshua Bloch") String name,
        @Schema(description = "Country", example = "USA") String country
) {
}
