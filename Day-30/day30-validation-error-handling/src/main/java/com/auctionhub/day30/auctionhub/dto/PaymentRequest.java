package com.auctionhub.day30.auctionhub.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record PaymentRequest(
        @NotNull(message = "Auction ID is required")
        @Positive(message = "Auction ID must be positive")
        Long auctionId,

        @NotNull(message = "Buyer ID is required")
        @Positive(message = "Buyer ID must be positive")
        Long buyerId,

        @NotNull(message = "Payment amount is required")
        @Positive(message = "Payment amount must be positive")
        BigDecimal amount,

        @NotBlank(message = "Payment method is required")
        @Pattern(regexp = "^(CARD|UPI|NET_BANKING)$", message = "Payment method must be CARD, UPI, or NET_BANKING")
        String paymentMethod
) {
}
