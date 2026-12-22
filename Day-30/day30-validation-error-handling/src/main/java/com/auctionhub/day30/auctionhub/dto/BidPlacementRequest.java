package com.auctionhub.day30.auctionhub.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record BidPlacementRequest(
        @NotNull(message = "Auction ID is required")
        @Positive(message = "Auction ID must be positive")
        Long auctionId,

        @NotNull(message = "Bidder ID is required")
        @Positive(message = "Bidder ID must be positive")
        Long bidderId,

        @NotNull(message = "Bid amount is required")
        @Positive(message = "Bid amount must be positive")
        BigDecimal amount
) {
}
