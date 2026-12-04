package com.auction.service;

import com.auction.concurrency.ConcurrencyConceptsDemo;
import com.auction.exception.AuctionNotFoundException;
import com.auction.model.Auction;
import com.auction.model.Bid;
import com.auction.model.ListingStatus;
import com.auction.model.Seller;
import com.auction.repository.BidRepository;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Day 16 & Day 17 Auction System Integration:
 * - Uses CompletableFuture for concurrent read-only briefing & notification preparation.
 * - Day 17: Uses Map.of() status badges, switch expression lifecycle guidance,
 *   Text Block notification templates, and selective var inference.
 */
public class AuctionAsyncService {

    public static final Map<ListingStatus, String> STATUS_BADGES = Map.of(
            ListingStatus.PENDING, "[PENDING REVIEW]",
            ListingStatus.APPROVED, "[LIVE]",
            ListingStatus.REJECTED, "[REJECTED]",
            ListingStatus.CLOSED, "[CLOSED]"
    );

    public record AuctionBriefingReport(
            int auctionId,
            String productName,
            String bidStatusSummary,
            String sellerSubscriptionStatus,
            String notificationPreview,
            long remainingMinutes
    ) {}

    private final AuctionManager auctionManager;
    private final BidRepository bidRepository;
    private final SubscriptionCalculator subscriptionCalculator;

    public AuctionAsyncService(AuctionManager auctionManager,
                               BidRepository bidRepository,
                               SubscriptionCalculator subscriptionCalculator) {
        this.auctionManager = Objects.requireNonNull(auctionManager, "AuctionManager cannot be null");
        this.bidRepository = Objects.requireNonNull(bidRepository, "BidRepository cannot be null");
        this.subscriptionCalculator = Objects.requireNonNull(subscriptionCalculator, "SubscriptionCalculator cannot be null");
    }

    /**
     * Concurrently prepares an AuctionBriefingReport by running three independent read-only tasks:
     * 1. Highest bid & reserve status lookup (supplyAsync + thenApply)
     * 2. Seller subscription status check (supplyAsync + thenApply + exceptionally)
     * 3. Combined notification preview (thenCombine + exceptionally)
     */
    public CompletableFuture<AuctionBriefingReport> prepareAuctionBriefingAsync(
            int auctionId, LocalDateTime referenceTime) {

        Auction auction = auctionManager.findById(auctionId)
                .orElseThrow(() -> new AuctionNotFoundException(auctionId));
        LocalDateTime checkTime = referenceTime != null ? referenceTime : LocalDateTime.now();

        ExecutorService pool = Executors.newFixedThreadPool(3);

        CompletableFuture<String> bidStatusFuture = CompletableFuture
                .supplyAsync(() -> bidRepository.findHighestBid(auctionId), pool)
                .thenApply(highestOpt -> formatBidStatus(auction, highestOpt))
                .exceptionally(ex -> "Bid lookup unavailable: " + ex.getMessage());

        CompletableFuture<String> sellerSubFuture = CompletableFuture
                .supplyAsync(() -> Optional.ofNullable(auction.getSeller())
                        .map(Seller::getSubscriptionExpiryDate)
                        .map(expiry -> subscriptionCalculator.calculateDaysRemaining(checkTime.toLocalDate(), expiry).message())
                        .orElse("Seller subscription info unavailable"), pool)
                .exceptionally(ex -> "Subscription check failed: " + ex.getMessage());

        var notificationFuture = bidStatusFuture.thenCombine(
                sellerSubFuture,
                (bidStatus, subStatus) -> formatAuctionNotificationTemplate(auction, bidStatus, subStatus)
        ).exceptionally(ex -> "[NOTIFICATION FALLBACK] Auction #" + auction.getId());

        return CompletableFuture.allOf(bidStatusFuture, sellerSubFuture, notificationFuture)
                .thenApply(ignored -> {
                    Duration remaining = auction.getRemainingDuration(checkTime);
                    return new AuctionBriefingReport(
                            auction.getId(),
                            auction.getProductName(),
                            bidStatusFuture.join(),
                            sellerSubFuture.join(),
                            notificationFuture.join(),
                            remaining.toMinutes()
                    );
                })
                .whenComplete((res, err) -> pool.shutdown());
    }

    /**
     * Day 17 Text Block notification template using Map.of() status badges and switch expression guidance.
     */
    public String formatAuctionNotificationTemplate(Auction auction, String bidStatus, String subscriptionStatus) {
        String badge = STATUS_BADGES.getOrDefault(auction.getStatus(), "[UNKNOWN]");
        String guidance = auction.getStatus().getLifecycleGuidance();
        return """
                [NOTIFICATION] %s Auction #%d - %s
                  Bid Status   : %s
                  Subscription : %s
                  Guidance     : %s
                """.formatted(badge, auction.getId(), auction.getProductName(),
                bidStatus, subscriptionStatus, guidance).stripTrailing();
    }

    /**
     * Concurrently prepares notification messages for multiple auctions using allOf() + exceptionally().
     */
    public List<String> prepareBulkNotifications(List<Auction> auctions) {
        if (auctions == null || auctions.isEmpty()) {
            return List.of();
        }
        ExecutorService pool = Executors.newFixedThreadPool(Math.min(4, auctions.size()));
        try {
            List<CompletableFuture<String>> futures = auctions.stream()
                    .map(auction -> CompletableFuture
                            .supplyAsync(() -> {
                                if (auction == null) {
                                    throw new IllegalArgumentException("Null auction entry skipped");
                                }
                                return String.format("Alert for Auction #%d (%s): Current Bid INR %,.2f [%s]",
                                        auction.getId(), auction.getProductName(),
                                        auction.getCurrentBid(), auction.getStatus());
                            }, pool)
                            .exceptionally(ex -> "Skipped invalid auction entry: " + ex.getMessage()))
                    .toList();

            CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();
            return futures.stream().map(CompletableFuture::join).toList();
        } finally {
            ConcurrencyConceptsDemo.shutdownExecutorSafely(pool);
        }
    }

    private String formatBidStatus(Auction auction, Optional<Bid> highestOpt) {
        if (highestOpt.isEmpty()) {
            return String.format("No bids yet (Starting: INR %,.2f)", auction.getStartingPrice());
        }
        Bid highest = highestOpt.get();
        boolean reserveMet = highest.getAmount() >= auction.getReservePrice();
        return String.format("Highest Bid: INR %,.2f by %s (%s)",
                highest.getAmount(), highest.getBidderName(),
                reserveMet ? "Reserve Met" : "Below Reserve");
    }
}
