package com.auction.app;

import com.auction.model.Auction;
import com.auction.model.AuctionRole;
import com.auction.model.Bidder;
import com.auction.model.ListingStatus;
import com.auction.model.Seller;
import com.auction.repository.BidRepository;
import com.auction.repository.InMemoryBidRepository;
import com.auction.service.AuctionManager;
import com.auction.service.AuctionReportService;
import com.auction.service.AuthService;
import com.auction.service.BiddingService;
import com.auction.streams.SalesAnalytics;

import java.time.LocalDateTime;
import java.util.DoubleSummaryStatistics;
import java.util.List;
import java.util.Map;

/**
 * Day 14 Main Application: Java Streams API in the Online Auction System.
 *
 * Runs:
 * 1. Standalone SalesAnalytics practice suite (Stream creation, intermediate/terminal ops,
 *    7 Collectors, 1,000-order analytics, stream laziness, sequential vs parallel benchmark).
 * 2. Live Online Auction System reporting powered by AuctionReportService & Stream-refactored services.
 */
public class Day14App {

    public static void main(String[] args) {
        System.out.println("=================================================================");
        System.out.println("         ONLINE AUCTION SYSTEM - DAY 14: STREAMS API");
        System.out.println("=================================================================");

        // Part 1: Run standalone SalesAnalytics practice program
        SalesAnalytics.main(args);

        // Part 2: Run Stream-based Online Auction System Reports
        runAuctionReportsDemo();
    }

    public static void runAuctionReportsDemo() {
        System.out.println("\n=================================================================");
        System.out.println("   ONLINE AUCTION SYSTEM - STREAM ANALYTICS & REPORTS");
        System.out.println("=================================================================");

        AuthService authService = new AuthService();
        Seller sellerPriya = (Seller) authService.registerUser("priya_s", "pass1234", "Priya Nair",
                "priya@auction.com", AuctionRole.SELLER, "Priya Collectibles", 0.0);
        Bidder krishna = (Bidder) authService.findByUsername("krishna");
        Bidder meera = (Bidder) authService.findByUsername("meera");
        Bidder arjun = (Bidder) authService.registerUser("arjun", "pass1234", "Arjun Rao",
                "arjun@auction.com", AuctionRole.BIDDER, "", 350000.0);

        AuctionManager auctionManager = new AuctionManager();
        LocalDateTime now = LocalDateTime.now();

        Auction watch = auctionManager.createListing(sellerPriya, "Omega Seamaster", "Watches",
                "Swiss automatic diver watch", 180000.0, 210000.0, now.minusHours(1), now.plusDays(3));
        auctionManager.moderateListing(watch.getId(), "admin", true, "Authenticated luxury timepiece.");

        Auction coinSet = auctionManager.createListing(sellerPriya, "1947 Silver Rupee Set", "Collectibles",
                "Mint condition heritage coin set", 12000.0, 15000.0, now.minusHours(1), now.plusDays(2));
        auctionManager.moderateListing(coinSet.getId(), "admin", true, "Verified historical collectible.");

        BiddingService biddingService = new BiddingService();
        BidRepository bidRepository = new InMemoryBidRepository();

        for (Auction approved : auctionManager.getApprovedAuctions()) {
            biddingService.registerAuction(approved);
        }

        // Place realistic bids across approved auctions
        Auction macbook = auctionManager.findById(1001);
        biddingService.placeBid(macbook.getId(), krishna, 120000.0, now.plusMinutes(1));
        biddingService.placeBid(macbook.getId(), meera, 130000.0, now.plusMinutes(2));
        biddingService.placeBid(watch.getId(), arjun, 185000.0, now.plusMinutes(3));
        biddingService.placeBid(watch.getId(), meera, 195000.0, now.plusMinutes(4));
        biddingService.placeBid(coinSet.getId(), krishna, 14000.0, now.plusMinutes(5));

        biddingService.getAllBids().forEach(bidRepository::save);

        AuctionReportService reportService = new AuctionReportService();
        List<Auction> allAuctions = auctionManager.getAllAuctions();
        List<com.auction.model.Bid> allBids = bidRepository.findAll();

        System.out.println("\n1. Active Approved Auctions (" + reportService.getActiveAuctions(allAuctions, now).size() + "):");
        reportService.getActiveAuctions(allAuctions, now)
                .forEach(a -> System.out.println("   - " + a.getProductName() + " [" + a.getCategory() + "] Current: INR "
                        + String.format("%,.2f", a.getCurrentBid())));

        System.out.println("\n2. Auctions Sorted by Highest Current Bid:");
        reportService.getAuctionsSortedByHighestBidDesc(allAuctions)
                .forEach(a -> System.out.printf("   - %-28s | INR %,.2f | %s%n",
                        a.getProductName(), a.getCurrentBid(), a.getStatus()));

        System.out.println("\n3. Bid Counts per Auction:");
        reportService.getBidCountsByAuction(allBids)
                .forEach((auctionId, count) -> System.out.println("   - Auction #" + auctionId + ": " + count + " bid(s)"));

        System.out.println("\n4. Auctions Grouped by Category:");
        reportService.groupAuctionsByCategory(allAuctions)
                .forEach((cat, list) -> System.out.println("   - " + cat + ": " + list.size() + " listing(s)"));

        System.out.println("\n5. Auctions Grouped by ListingStatus:");
        Map<ListingStatus, List<Auction>> byStatus = reportService.groupAuctionsByStatus(allAuctions);
        byStatus.forEach((status, list) -> System.out.println("   - " + status + ": " + list.size() + " listing(s)"));

        DoubleSummaryStatistics valueStats = reportService.getAuctionValueStatistics(allAuctions);
        System.out.printf("%n6. Total Auction Catalogue Value: INR %,.2f (Avg: INR %,.2f, Max: INR %,.2f)%n",
                valueStats.getSum(), valueStats.getAverage(), valueStats.getMax());

        System.out.println("\n7. Top Bidders & Bidder Activity Report:");
        reportService.getTopBidders(allBids, 3)
                .forEach(b -> System.out.printf("   - %-10s | Bids: %d | Total Volume: INR %,.2f | Max Bid: INR %,.2f | Auctions: %d%n",
                        b.bidderName(), b.totalBids(), b.totalBidVolume(), b.highestSingleBid(), b.auctionsParticipated()));

        System.out.println("\n8. Seller-Wise Auction Summary:");
        reportService.generateSellerSummaries(allAuctions)
                .forEach(s -> System.out.printf("   - %-12s | Listings: %d | Approved: %d | Total Value: INR %,.2f%n",
                        s.sellerName(), s.totalListings(), s.approvedCount(), s.totalCurrentValue()));
    }
}
