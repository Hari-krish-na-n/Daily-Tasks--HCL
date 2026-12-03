package com.auction.service;

import com.auction.exception.AuctionNotFoundException;
import com.auction.model.Auction;
import com.auction.model.Bid;
import com.auction.repository.BidRepository;
import com.auction.repository.InMemoryBidRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Day 16 - AuctionAsyncService CompletableFuture Integration Tests")
public class AuctionAsyncServiceTest {

    @Test
    @DisplayName("prepareAuctionBriefingAsync aggregates bid status, subscription, and notification concurrently")
    void testPrepareAuctionBriefingAsync() {
        ZoneId ist = ZoneId.of("Asia/Kolkata");
        Instant fixedInstant = LocalDateTime.of(2026, 12, 3, 12, 0).atZone(ist).toInstant();
        Clock fixedClock = Clock.fixed(fixedInstant, ist);

        AuctionManager auctionManager = new AuctionManager(fixedClock);
        BidRepository bidRepository = new InMemoryBidRepository();
        SubscriptionCalculator calculator = new SubscriptionCalculator(fixedClock);

        LocalDateTime now = LocalDateTime.now(fixedClock);
        bidRepository.save(new Bid(1, 1001, 201, "Krishna", 145000.0, now.minusMinutes(10)));

        AuctionAsyncService asyncService = new AuctionAsyncService(auctionManager, bidRepository, calculator);
        AuctionAsyncService.AuctionBriefingReport report =
                asyncService.prepareAuctionBriefingAsync(1001, now).join();

        assertEquals(1001, report.auctionId());
        assertEquals("MacBook Pro M3", report.productName());
        assertTrue(report.bidStatusSummary().contains("Reserve Met"));
        assertTrue(report.sellerSubscriptionStatus().contains("ACTIVE"));
        assertTrue(report.notificationPreview().contains("Auction #1001"));
        assertEquals(5 * 24 * 60L, report.remainingMinutes());
    }

    @Test
    @DisplayName("prepareAuctionBriefingAsync throws AuctionNotFoundException for missing auction ID")
    void testPrepareBriefingMissingAuction() {
        AuctionAsyncService asyncService = new AuctionAsyncService(
                new AuctionManager(), new InMemoryBidRepository(), new SubscriptionCalculator());

        assertThrows(AuctionNotFoundException.class,
                () -> asyncService.prepareAuctionBriefingAsync(9999, LocalDateTime.now()));
    }

    @Test
    @DisplayName("prepareBulkNotifications recovers gracefully via exceptionally() when a null entry is present")
    void testBulkNotificationsWithGracefulRecovery() {
        AuctionManager manager = new AuctionManager();
        AuctionAsyncService asyncService = new AuctionAsyncService(
                manager, new InMemoryBidRepository(), new SubscriptionCalculator());

        List<Auction> mixed = Arrays.asList(manager.findById(1001).orElseThrow(), null);
        List<String> notifications = asyncService.prepareBulkNotifications(mixed);

        assertEquals(2, notifications.size());
        assertTrue(notifications.get(0).contains("MacBook Pro M3"));
        assertTrue(notifications.get(1).contains("Skipped invalid auction entry"));
    }
}
