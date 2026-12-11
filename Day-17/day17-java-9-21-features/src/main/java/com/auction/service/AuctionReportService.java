package com.auction.service;

import com.auction.model.Auction;
import com.auction.model.Bid;
import com.auction.model.ListingStatus;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.DoubleSummaryStatistics;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * Pure read-only reporting service for the Online Auction System powered by the Java Streams API.
 *
 * All report methods avoid external mutable state and side effects inside stream pipelines,
 * using Collectors for grouping, counting, summarizing, and immutable record projections.
 */
public class AuctionReportService {

    public record BidderActivitySummary(
            int bidderId,
            String bidderName,
            long totalBids,
            long proxyBids,
            double totalBidVolume,
            double highestSingleBid,
            long auctionsParticipated
    ) {}

    public record SellerAuctionSummary(
            int sellerId,
            String sellerName,
            long totalListings,
            long approvedCount,
            long closedCount,
            double totalCurrentValue
    ) {}

    public record StatusAuctionSummary(
            ListingStatus status,
            long auctionCount,
            BigDecimal totalCurrentBidValue
    ) {}

    /**
     * Lists active auctions (status is APPROVED, started by referenceTime, and endTime is after referenceTime).
     */
    public List<Auction> getActiveAuctions(List<Auction> auctions, LocalDateTime referenceTime) {
        if (auctions == null) {
            return List.of();
        }
        LocalDateTime now = referenceTime != null ? referenceTime : LocalDateTime.now();
        return auctions.stream()
                .filter(Objects::nonNull)
                .filter(Auction::isApproved)
                .filter(a -> a.getStartTime() == null || !now.isBefore(a.getStartTime()))
                .filter(a -> a.getEndTime() != null && a.getEndTime().isAfter(now))
                .toList();
    }

    /**
     * Day 23 Improvement: Pure read-only formatted summary lines for currently active auctions
     * sorted deterministically by closing deadline ascending.
     */
    public List<String> getActiveAuctionDisplaySummaries(List<Auction> auctions, LocalDateTime referenceTime) {
        return getActiveAuctions(auctions, referenceTime).stream()
                .sorted(Comparator.comparing(Auction::getEndTime)
                        .thenComparingInt(Auction::getId))
                .map(a -> String.format(Locale.US, "%s - Current Bid: INR %,.2f",
                        a.getProductName(),
                        BigDecimal.valueOf(a.getCurrentBid()).setScale(2, RoundingMode.HALF_UP)))
                .toList();
    }

    /**
     * Day 23 Improvement: Groups auctions by ListingStatus with counts and exact BigDecimal totals.
     */
    public Map<ListingStatus, StatusAuctionSummary> summarizeAuctionsByStatus(List<Auction> auctions) {
        if (auctions == null || auctions.isEmpty()) {
            return Map.of();
        }
        return auctions.stream()
                .filter(Objects::nonNull)
                .collect(Collectors.groupingBy(
                        Auction::getStatus,
                        () -> new EnumMap<>(ListingStatus.class),
                        Collectors.collectingAndThen(
                                Collectors.toList(),
                                list -> new StatusAuctionSummary(
                                        list.get(0).getStatus(),
                                        list.size(),
                                        list.stream()
                                                .map(a -> BigDecimal.valueOf(a.getCurrentBid()))
                                                .reduce(BigDecimal.ZERO, BigDecimal::add)
                                                .setScale(2, RoundingMode.HALF_UP)
                                )
                        )
                ));
    }

    /**
     * Filters approved auctions.
     */
    public List<Auction> getApprovedAuctions(List<Auction> auctions) {
        if (auctions == null) {
            return List.of();
        }
        return auctions.stream()
                .filter(Objects::nonNull)
                .filter(Auction::isApproved)
                .toList();
    }

    /**
     * Sorts auctions by current highest bid descending, breaking ties by auction ID ascending.
     */
    public List<Auction> getAuctionsSortedByHighestBidDesc(List<Auction> auctions) {
        if (auctions == null) {
            return List.of();
        }
        return auctions.stream()
                .filter(Objects::nonNull)
                .sorted(Comparator.comparingDouble(Auction::getCurrentBid).reversed()
                        .thenComparingInt(Auction::getId))
                .toList();
    }

    /**
     * Calculates total number of bids placed per auction ID using groupingBy() + counting().
     */
    public Map<Integer, Long> getBidCountsByAuction(List<Bid> bids) {
        if (bids == null) {
            return Map.of();
        }
        return bids.stream()
                .filter(Objects::nonNull)
                .collect(Collectors.groupingBy(
                        Bid::getAuctionId,
                        TreeMap::new,
                        Collectors.counting()
                ));
    }

    /**
     * Groups auctions by category (case-preserved, sorted by category name).
     */
    public Map<String, List<Auction>> groupAuctionsByCategory(List<Auction> auctions) {
        if (auctions == null) {
            return Map.of();
        }
        return auctions.stream()
                .filter(Objects::nonNull)
                .collect(Collectors.groupingBy(
                        a -> a.getCategory() != null ? a.getCategory() : "General",
                        TreeMap::new,
                        Collectors.toList()
                ));
    }

    /**
     * Groups auctions by ListingStatus.
     */
    public Map<ListingStatus, List<Auction>> groupAuctionsByStatus(List<Auction> auctions) {
        if (auctions == null) {
            return Map.of();
        }
        return auctions.stream()
                .filter(Objects::nonNull)
                .collect(Collectors.groupingBy(Auction::getStatus));
    }

    /**
     * Calculates total current bid value across all given auctions.
     */
    public double calculateTotalAuctionValue(List<Auction> auctions) {
        if (auctions == null) {
            return 0.0;
        }
        return auctions.stream()
                .filter(Objects::nonNull)
                .mapToDouble(Auction::getCurrentBid)
                .sum();
    }

    /**
     * Computes summary statistics (count, sum, min, average, max) for auction values.
     */
    public DoubleSummaryStatistics getAuctionValueStatistics(List<Auction> auctions) {
        if (auctions == null) {
            return new DoubleSummaryStatistics();
        }
        return auctions.stream()
                .filter(Objects::nonNull)
                .collect(Collectors.summarizingDouble(Auction::getCurrentBid));
    }

    /**
     * Generates per-bidder activity summaries sorted by total bid volume descending.
     */
    public List<BidderActivitySummary> generateBidderActivityReport(List<Bid> bids) {
        if (bids == null || bids.isEmpty()) {
            return List.of();
        }
        return bids.stream()
                .filter(Objects::nonNull)
                .collect(Collectors.groupingBy(Bid::getBidderId))
                .values()
                .stream()
                .map(bidderBids -> {
                    Bid first = bidderBids.get(0);
                    long totalBids = bidderBids.size();
                    long proxyBids = bidderBids.stream().filter(Bid::isProxy).count();
                    double totalVolume = bidderBids.stream().mapToDouble(Bid::getAmount).sum();
                    double maxSingle = bidderBids.stream().mapToDouble(Bid::getAmount).max().orElse(0.0);
                    long distinctAuctions = bidderBids.stream().map(Bid::getAuctionId).distinct().count();
                    return new BidderActivitySummary(
                            first.getBidderId(),
                            first.getBidderName(),
                            totalBids,
                            proxyBids,
                            totalVolume,
                            maxSingle,
                            distinctAuctions
                    );
                })
                .sorted(Comparator.comparingDouble(BidderActivitySummary::totalBidVolume).reversed()
                        .thenComparingInt(BidderActivitySummary::bidderId))
                .toList();
    }

    /**
     * Returns top N bidders ranked by total bid volume descending.
     */
    public List<BidderActivitySummary> getTopBidders(List<Bid> bids, int limit) {
        if (limit <= 0) {
            return List.of();
        }
        return generateBidderActivityReport(bids).stream()
                .limit(limit)
                .toList();
    }

    /**
     * Produces seller-wise auction summaries sorted by total current bid value descending.
     */
    public List<SellerAuctionSummary> generateSellerSummaries(List<Auction> auctions) {
        if (auctions == null || auctions.isEmpty()) {
            return List.of();
        }
        return auctions.stream()
                .filter(Objects::nonNull)
                .filter(a -> a.getSeller() != null)
                .collect(Collectors.groupingBy(a -> a.getSeller().getId()))
                .values()
                .stream()
                .map(sellerAuctions -> {
                    var seller = sellerAuctions.get(0).getSeller();
                    long total = sellerAuctions.size();
                    long approved = sellerAuctions.stream().filter(Auction::isApproved).count();
                    long closed = sellerAuctions.stream()
                            .filter(a -> a.getStatus() == ListingStatus.CLOSED)
                            .count();
                    double totalValue = sellerAuctions.stream()
                            .mapToDouble(Auction::getCurrentBid)
                            .sum();
                    return new SellerAuctionSummary(
                            seller.getId(),
                            seller.getName(),
                            total,
                            approved,
                            closed,
                            totalValue
                    );
                })
                .sorted(Comparator.comparingDouble(SellerAuctionSummary::totalCurrentValue).reversed()
                        .thenComparingInt(SellerAuctionSummary::sellerId))
                .toList();
    }
}
