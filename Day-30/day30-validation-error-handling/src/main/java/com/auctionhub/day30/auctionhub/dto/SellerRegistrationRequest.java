package com.auctionhub.day30.auctionhub.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record SellerRegistrationRequest(
        @NotBlank(message = "Username is required")
        @Size(min = 3, max = 40, message = "Username must be between 3 and 40 characters")
        String username,

        @NotBlank(message = "Email is required")
        @Email(message = "Email must be valid")
        String email,

        @NotBlank(message = "Store name is required")
        @Size(min = 2, max = 80, message = "Store name must be between 2 and 80 characters")
        String storeName,

        @Pattern(regexp = "^[0-9]{10}$", message = "Phone number must be 10 digits")
        String phone
) {
}
