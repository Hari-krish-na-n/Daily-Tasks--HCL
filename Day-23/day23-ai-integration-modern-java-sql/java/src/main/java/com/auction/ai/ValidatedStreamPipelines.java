package com.auction.ai;

import com.auction.ai.AuctionModels.AuctionRecord;
import com.auction.ai.AuctionModels.AuctionStatus;
import com.auction.ai.AuctionModels.BidRecord;
import com.auction.ai.AuctionModels.BidderSummary;
import com.auction.ai.AuctionModels.StatusSummary;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Validated and corrected Java Stream pipelines for Day 23.
 * All methods are pure, side-effect free, null-safe, and deterministic.
 */
public class ValidatedStreamPipelines {

    /**
     * Pipeline 1 (Corrected): Filter Active Auctions.
     * - Requires status == ACTIVE AND startTime <= referenceTime AND endTime > referenceTime.
     * - Does not modify the source list or rely on external mutable state.
     * - Sorts deterministically by endTime ASC, then auctionId ASC.
     */
    public List<String> filterActiveAuctions(List<AuctionRecord> auctions, LocalDateTime referenceTime) {
        if (auctions == null || auctions.isEmpty()) {
            return List.of();
        }
        LocalDateTime now = Objects.requireNonNull(referenceTime, "referenceTime cannot be null");

        return auctions.stream()
                .filter(Objects::nonNull)
                .filter(a -> a.status() == AuctionStatus.ACTIVE)
                .filter(a -> !now.isBefore(a.startTime()) && a.endTime().isAfter(now))
                .sorted(Comparator.comparing(AuctionRecord::endTime)
                        .thenComparingInt(AuctionRecord::auctionId))
                .map(a -> String.format(Locale.US, "%s - Current Bid: INR %,.2f",
                        a.title(),
                        a.currentBid().setScale(2, RoundingMode.HALF_UP)))
                .toList();
    }

    /**
     * Pipeline 2 (Corrected): Top 5 Bidders by total bid amount.
     * - Groups by unique bidderId using a sequential collector (no parallel race condition).
     * - Sums exact BigDecimal values using BigDecimal::add.
     * - Sorts descending by totalBidAmount, breaking ties deterministically by bidderId ASC.
     * - Handles empty inputs and fewer than 5 bidders safely.
     */
    public List<BidderSummary> getTopFiveBidders(List<BidRecord> bids) {
        if (bids == null || bids.isEmpty()) {
            return List.of();
        }

        return bids.stream()
                .filter(Objects::nonNull)
                .collect(Collectors.groupingBy(BidRecord::bidderId))
                .values()
                .stream()
                .map(bidderBids -> {
                    BidRecord sample = bidderBids.get(0);
                    BigDecimal totalAmount = bidderBids.stream()
                            .map(BidRecord::amount)
                            .reduce(BigDecimal.ZERO, BigDecimal::add)
                            .setScale(2, RoundingMode.HALF_UP);
                    return new BidderSummary(
                            sample.bidderId(),
                            sample.bidderName(),
                            bidderBids.size(),
                            totalAmount
                    );
                })
                .sorted(Comparator.comparing(BidderSummary::totalBidAmount).reversed()
                        .thenComparingInt(BidderSummary::bidderId))
                .limit(5)
                .toList();
    }

    /**
     * Pipeline 3 (Validated): Auction Summary grouped by status.
     * - Groups by AuctionStatus into a deterministic EnumMap.
     * - Computes count and exact BigDecimal monetary total per status without double counting.
     */
    public Map<AuctionStatus, StatusSummary> summarizeAuctionsByStatus(List<AuctionRecord> auctions) {
        if (auctions == null || auctions.isEmpty()) {
            return Map.of();
        }

        return auctions.stream()
                .filter(Objects::nonNull)
                .collect(Collectors.groupingBy(
                        AuctionRecord::status,
                        () -> new EnumMap<>(AuctionStatus.class),
                        Collectors.collectingAndThen(
                                Collectors.toList(),
                                statusAuctions -> new StatusSummary(
                                        statusAuctions.get(0).status(),
                                        statusAuctions.size(),
                                        statusAuctions.stream()
                                                .map(AuctionRecord::currentBid)
                                                .reduce(BigDecimal.ZERO, BigDecimal::add)
                                                .setScale(2, RoundingMode.HALF_UP)
                                )
                        )
                ));
    }

    /**
     * Produces readable summary lines for all grouped statuses in enum declaration order.
     */
    public List<String> formatStatusSummaryLines(List<AuctionRecord> auctions) {
        return summarizeAuctionsByStatus(auctions).values().stream()
                .map(s -> String.format(Locale.US, "%s -> Count: %d, Total Current Bid: INR %,.2f",
                        s.status(), s.auctionCount(), s.totalCurrentBidValue()))
                .toList();
    }
}
