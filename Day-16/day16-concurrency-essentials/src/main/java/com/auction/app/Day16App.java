package com.auction.app;

import com.auction.concurrency.ConcurrencyConceptsDemo;
import com.auction.concurrency.PriceAggregator;
import com.auction.model.Auction;
import com.auction.model.Bid;
import com.auction.repository.BidRepository;
import com.auction.repository.InMemoryBidRepository;
import com.auction.service.AuctionAsyncService;
import com.auction.service.AuctionManager;
import com.auction.service.SubscriptionCalculator;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Day 16 Main Application: Concurrency Essentials + Online Auction System Async Integration.
 */
public class Day16App {

    public static void main(String[] args) {
        System.out.println("=================================================================");
        System.out.println("      ONLINE AUCTION SYSTEM - DAY 16: CONCURRENCY ESSENTIALS");
        System.out.println("=================================================================");

        // 1. Core Concurrency Concepts
        ConcurrencyConceptsDemo.demonstrateThreadsVsExecutors();
        ConcurrencyConceptsDemo.demonstrateCallableVsRunnableAndFuture();
        ConcurrencyConceptsDemo.demonstrateCompletableFutureBasics();

        // 2. PriceAggregator Lab (Sequential, ExecutorService, CompletableFuture, Comparison, Failure)
        PriceAggregator.main(args);

        // 3. Online Auction System CompletableFuture Integration
        runAuctionAsyncIntegrationDemo();
    }

    public static void runAuctionAsyncIntegrationDemo() {
        System.out.println("\n=================================================================");
        System.out.println("   ONLINE AUCTION SYSTEM - ASYNC BRIEFING & BULK NOTIFICATIONS");
        System.out.println("=================================================================");

        AuctionManager auctionManager = new AuctionManager();
        BidRepository bidRepository = new InMemoryBidRepository();
        SubscriptionCalculator subscriptionCalculator = new SubscriptionCalculator();

        bidRepository.save(new Bid(5001, 1001, 103, "Krishna", 142000.0, LocalDateTime.now().minusMinutes(5)));

        AuctionAsyncService asyncService = new AuctionAsyncService(
                auctionManager, bidRepository, subscriptionCalculator);

        AuctionAsyncService.AuctionBriefingReport report = asyncService
                .prepareAuctionBriefingAsync(1001, LocalDateTime.now())
                .join();

        System.out.println("\n1. Concurrent Auction Briefing (Auction #1001):");
        System.out.println("   Product:      " + report.productName());
        System.out.println("   Bid Status:   " + report.bidStatusSummary());
        System.out.println("   Subscription: " + report.sellerSubscriptionStatus());
        System.out.println("   Remaining:    " + report.remainingMinutes() + " minute(s)");
        System.out.println("   Preview:      " + report.notificationPreview());

        System.out.println("\n2. Concurrent Bulk Notification Preparation:");
        List<Auction> auctions = auctionManager.getAllAuctions();
        asyncService.prepareBulkNotifications(auctions)
                .forEach(msg -> System.out.println("   - " + msg));
    }
}
