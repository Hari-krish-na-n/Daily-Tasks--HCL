package com.auctionhub.day32.books.dto;

import com.auctionhub.day32.books.validation.ValidIsbn;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record BookPatchRequest(
        @Size(min = 2, max = 150) String title,
        @Size(min = 2, max = 100) String author,
        @ValidIsbn String isbn,
        @Size(min = 2, max = 60) String category,
        @Positive BigDecimal price,
        @Min(1450) @Max(2100) Integer publishedYear
) {
}
