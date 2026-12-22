package com.auctionhub.day30.books.dto;

import com.auctionhub.day30.books.validation.ValidIsbn;
import com.auctionhub.day30.books.validation.ValidationGroups.CreateGroup;
import com.auctionhub.day30.books.validation.ValidationGroups.PatchGroup;
import com.auctionhub.day30.books.validation.ValidationGroups.UpdateGroup;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * Single DTO demonstrating Bean Validation Groups across Create, Update, and Patch operations.
 */
public record BookGroupRequest(
        @NotNull(groups = UpdateGroup.class, message = "ID is required for full update")
        @Positive(groups = {UpdateGroup.class, PatchGroup.class}, message = "ID must be positive")
        Long id,

        @Positive(groups = {CreateGroup.class, UpdateGroup.class, PatchGroup.class}, message = "Author ID must be positive")
        Long authorId,

        @NotBlank(groups = {CreateGroup.class, UpdateGroup.class}, message = "Title is required")
        @Size(min = 2, max = 150, groups = {CreateGroup.class, UpdateGroup.class, PatchGroup.class},
                message = "Title must be between 2 and 150 characters")
        String title,

        @NotBlank(groups = {CreateGroup.class, UpdateGroup.class}, message = "Author is required")
        @Size(min = 2, max = 100, groups = {CreateGroup.class, UpdateGroup.class, PatchGroup.class},
                message = "Author must be between 2 and 100 characters")
        String author,

        @NotBlank(groups = {CreateGroup.class, UpdateGroup.class}, message = "ISBN is required")
        @ValidIsbn(groups = {CreateGroup.class, UpdateGroup.class, PatchGroup.class})
        String isbn,

        @NotBlank(groups = {CreateGroup.class, UpdateGroup.class}, message = "Category is required")
        String category,

        @NotNull(groups = {CreateGroup.class, UpdateGroup.class}, message = "Price is required")
        @Positive(groups = {CreateGroup.class, UpdateGroup.class, PatchGroup.class},
                message = "Price must be greater than zero")
        BigDecimal price,

        @NotNull(groups = {CreateGroup.class, UpdateGroup.class}, message = "Published year is required")
        @Min(value = 1450, groups = {CreateGroup.class, UpdateGroup.class, PatchGroup.class}, message = "Published year must be >= 1450")
        @Max(value = 2100, groups = {CreateGroup.class, UpdateGroup.class, PatchGroup.class}, message = "Published year must be <= 2100")
        Integer publishedYear
) {
}
