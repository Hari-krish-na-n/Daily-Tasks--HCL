package com.auctionhub.day32.books.dto;

import com.auctionhub.day32.books.validation.ValidIsbn;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record BookRequest(
        @NotBlank(message = "Title is required") @Size(min = 2, max = 150) String title,
        @NotBlank(message = "Author is required") @Size(min = 2, max = 100) String author,
        @NotBlank(message = "ISBN is required") @ValidIsbn String isbn,
        @NotBlank(message = "Category is required") @Size(min = 2, max = 60) String category,
        @NotNull(message = "Price is required") @Positive(message = "Price must be greater than zero") BigDecimal price,
        @NotNull(message = "Published year is required") @Min(1450) @Max(2100) Integer publishedYear
) {
}
