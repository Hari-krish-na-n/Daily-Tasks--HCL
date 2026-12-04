package com.auction.app;

import com.auction.model.AuctionCloseResult;
import com.auction.model.BidResult;
import com.auction.model.ListingStatus;
import com.auction.modernjava.ModernJavaLab;
import com.auction.repository.InMemoryBidRepository;
import com.auction.service.AuctionAsyncService;
import com.auction.service.AuctionManager;
import com.auction.service.SubscriptionCalculator;

import java.time.LocalDateTime;

/**
 * Day 17 Main Application: Java 9-21 Features + Modern APIs in the Online Auction System.
 */
public class Day17App {

    public static void main(String[] args) {
        System.out.println("=================================================================");
        System.out.println("      ONLINE AUCTION SYSTEM - DAY 17: JAVA 9-21 FEATURES");
        System.out.println("=================================================================");

        // Part 1: Run standalone Shape & Invoice Lab
        ModernJavaLab.main(args);

        // Part 2: Show Day 17 Modern Java refactorings inside the Online Auction System
        runAuctionSystemModernJavaDemo();
    }

    public static void runAuctionSystemModernJavaDemo() {
        System.out.println("\n" + "=".repeat(65));
        System.out.println("   ONLINE AUCTION SYSTEM - MODERN JAVA REFACTORING DEMO");
        System.out.println("=".repeat(65));

        var manager = new AuctionManager();
        var bidRepo = new InMemoryBidRepository();
        var subCalc = new SubscriptionCalculator();
        var asyncService = new AuctionAsyncService(manager, bidRepo, subCalc);

        System.out.println("\n1. Immutable Set.of() Categories: " + AuctionManager.SUPPORTED_CATEGORIES);
        System.out.println("2. Switch Expression Lifecycle Guidance:");
        for (var status : ListingStatus.values()) {
            System.out.println("   - " + status + ": " + status.getLifecycleGuidance());
        }

        System.out.println("\n3. Record DTOs (BidResult & AuctionCloseResult):");
        var bidResult = BidResult.failure("Sample bid below reserve");
        var closeResult = new AuctionCloseResult(1001, com.auction.model.AuctionCloseStatus.SOLD,
                145000.0, 140000.0, 103, "Krishna", "Winner declared");
        System.out.println("   - " + bidResult);
        System.out.println("   - " + closeResult);

        System.out.println("\n4. Text Block Auction Notification Template:");
        var report = asyncService.prepareAuctionBriefingAsync(1001, LocalDateTime.now()).join();
        report.notificationPreview().lines().forEach(line -> System.out.println("   " + line));
    }
}
