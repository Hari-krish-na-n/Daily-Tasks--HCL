package com.auction.ai;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Immutable Modern Java records for Day 23 AI validation exercises.
 * Uses BigDecimal for monetary fields to match SQL DECIMAL(12, 2) precision.
 */
public final class AuctionModels {

    private AuctionModels() {}

    public enum AuctionStatus {
        ACTIVE,
        PENDING,
        CLOSED
    }

    public record AuctionRecord(
            int auctionId,
            int sellerId,
            String sellerName,
            String title,
            AuctionStatus status,
            BigDecimal startingPrice,
            BigDecimal currentBid,
            LocalDateTime startTime,
            LocalDateTime endTime
    ) {
        public AuctionRecord {
            Objects.requireNonNull(title, "title cannot be null");
            Objects.requireNonNull(status, "status cannot be null");
            Objects.requireNonNull(startingPrice, "startingPrice cannot be null");
            Objects.requireNonNull(currentBid, "currentBid cannot be null");
            Objects.requireNonNull(startTime, "startTime cannot be null");
            Objects.requireNonNull(endTime, "endTime cannot be null");
        }
    }

    public record BidRecord(
            int bidId,
            int auctionId,
            int bidderId,
            String bidderName,
            BigDecimal amount,
            LocalDateTime bidTime
    ) {
        public BidRecord {
            Objects.requireNonNull(bidderName, "bidderName cannot be null");
            Objects.requireNonNull(amount, "amount cannot be null");
            Objects.requireNonNull(bidTime, "bidTime cannot be null");
        }
    }

    public record BidderSummary(
            int bidderId,
            String bidderName,
            long bidCount,
            BigDecimal totalBidAmount
    ) {}

    public record StatusSummary(
            AuctionStatus status,
            long auctionCount,
            BigDecimal totalCurrentBidValue
    ) {}
}
