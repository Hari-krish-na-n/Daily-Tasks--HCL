package com.auctionhub.day30.books.dto;

import com.auctionhub.day30.books.validation.ValidIsbn;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Full Book request DTO for POST and PUT endpoints with Bean Validation constraints.
 */
public record BookRequest(
        @Positive(message = "Author ID must be a positive number")
        Long authorId,

        @NotBlank(message = "Title is required")
        @Size(min = 2, max = 150, message = "Title must be between 2 and 150 characters")
        String title,

        @NotBlank(message = "Author is required")
        @Size(min = 2, max = 100, message = "Author must be between 2 and 100 characters")
        String author,

        @NotBlank(message = "ISBN is required")
        @Pattern(regexp = "^[0-9Xx\\-\\s]{10,17}$", message = "ISBN format must contain 10 or 13 digits (hyphens/spaces allowed)")
        @ValidIsbn
        String isbn,

        @NotBlank(message = "Category is required")
        @Size(min = 2, max = 60, message = "Category must be between 2 and 60 characters")
        String category,

        @NotNull(message = "Price is required")
        @Positive(message = "Price must be greater than zero")
        BigDecimal price,

        @NotNull(message = "Published year is required")
        @Min(value = 1450, message = "Published year must be >= 1450")
        @Max(value = 2100, message = "Published year must be <= 2100")
        Integer publishedYear,

        @Email(message = "Publisher email must be a valid email address")
        String publisherEmail,

        @Future(message = "Promotion end date must be in the future")
        LocalDate promotionEndDate
) {
}
