package com.auction.app;

import com.auction.functional.FilterEngine;
import com.auction.model.Auction;
import com.auction.model.AuctionItem;
import com.auction.model.AuctionRole;
import com.auction.model.Bidder;
import com.auction.model.ListingStatus;
import com.auction.model.Seller;
import com.auction.service.AuctionManager;
import com.auction.service.AuctionService;
import com.auction.service.AuditService;
import com.auction.service.AuthService;
import com.auction.service.BiddingService;
import com.auction.strategy.BidValidationStrategy;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;

/**
 * Day 13 Main Application: Functional Programming in the Online Auction System.
 *
 * Runs:
 * 1. Standalone FilterEngine practice demonstrations (Lambdas, Built-in Functional Interfaces,
 *    Predicate & Function composition, 4 Method Reference types, Custom @FunctionalInterface).
 * 2. Live Online Auction System integrations (Lambda BidValidationStrategy, EnumMap role factory,
 *    Predicate filtering, Comparator sorting, Consumer bid notifications, Supplier defaults).
 */
public class Day13App {

    public static void main(String[] args) {
        System.out.println("=================================================================");
        System.out.println("       ONLINE AUCTION SYSTEM - DAY 13: FUNCTIONAL PROGRAMMING");
        System.out.println("=================================================================");

        // Part 1: Run standalone FilterEngine exercises
        FilterEngine.main(args);

        // Part 2: Apply Functional Programming to the actual Online Auction System
        runAuctionSystemFunctionalDemo();
    }

    public static void runAuctionSystemFunctionalDemo() {
        System.out.println("\n=================================================================");
        System.out.println("   ONLINE AUCTION SYSTEM - FUNCTIONAL INTEGRATION DEMO");
        System.out.println("=================================================================");

        // 1. AuthService with EnumMap lambda factories, Predicate, Consumer, Supplier
        AuthService authService = new AuthService();
        authService.registerUser("anita", "pass1234", "Anita Verma", "anita@auction.com",
                AuctionRole.BIDDER, "", 150000.0);

        System.out.println("\n1. AuthService Predicate + Consumer + Supplier:");
        authService.processUsers(
                user -> user.getRole() == AuctionRole.BIDDER,
                user -> System.out.println("   [Bidder] " + user.getSummary())
        );
        System.out.println("   Default Guest via Supplier: " + authService.getDefaultGuestSupplier().get().getSummary());

        // 2. AuctionManager with Predicate composition, Method Reference, and Comparator sorting
        AuctionManager auctionManager = new AuctionManager();
        Seller seller = (Seller) authService.findByUsername("ravi");
        Auction watch = auctionManager.createListing(seller, "Seiko Presage Watch", "Watches",
                "Automatic mechanical dress watch", 35000.0, 40000.0,
                LocalDateTime.now(), LocalDateTime.now().plusDays(4));
        auctionManager.moderateListing(watch.getId(), "admin", true, "Verified authentic watch.");

        System.out.println("\n2. AuctionManager Predicate Filtering & Method Reference Sorting:");
        Predicate<Auction> approved = Auction::isApproved;
        Predicate<Auction> highReserve = a -> a.getReservePrice() >= 30000.0;
        List<String> summaries = auctionManager.mapAuctions(
                approved.and(highReserve),
                Auction::getSummary
        );
        summaries.forEach(s -> System.out.println("   " + s));

        System.out.println("   All Auctions sorted by Starting Price descending (Comparator.comparingDouble):");
        auctionManager.getAuctionsSorted(Comparator.comparingDouble(Auction::getStartingPrice).reversed())
                .forEach(a -> System.out.printf("   - %s (INR %,.2f)%n", a.getProductName(), a.getStartingPrice()));

        // 3. AuctionService using lambda BidValidationStrategy (@FunctionalInterface)
        System.out.println("\n3. AuctionService with Lambda BidValidationStrategy:");
        AuditService auditService = new AuditService();
        BidValidationStrategy minimumDoubleIncrementLambda = (item, bidder, amount) ->
                item.isActive()
                        && amount >= item.getCurrentBid() + 1000.0
                        && bidder.getMaxBudget() >= amount;

        AuctionService auctionService = new AuctionService(minimumDoubleIncrementLambda, auditService);
        auctionService.addItem(new AuctionItem(501, "4K OLED Monitor", 45000.0));
        Bidder krishna = (Bidder) authService.findByUsername("krishna");

        boolean accepted = auctionService.placeBid(501, krishna, 46500.0);
        System.out.println("   Lambda strategy bid INR 46,500 accepted? " + accepted);
        System.out.println("   Default AuctionItem via Supplier: " + auctionService.getDefaultItemSupplier().get());

        // 4. BiddingService with Consumer<Bid> listener & Predicate<Bid> query
        System.out.println("\n4. BiddingService with Consumer<Bid> Listener & Predicate<Bid> Filter:");
        BiddingService biddingService = new BiddingService();
        biddingService.registerAuction(watch);
        biddingService.setOnBidPlacedListener(bid ->
                System.out.println("   [LIVE BID EVENT] " + bid.getSummary()));
        biddingService.setProxyBid(watch.getId(), krishna.getId(), 42000.0);

        Bidder meera = (Bidder) authService.findByUsername("meera");
        biddingService.placeBid(watch.getId(), meera, 35500.0, LocalDateTime.now().plusMinutes(5));

        List<com.auction.model.Bid> proxyBids = biddingService.getBidsMatching(
                watch.getId(),
                com.auction.model.Bid::isProxy
        );
        System.out.println("   Automated proxy bids recorded (filtered by Bid::isProxy): " + proxyBids.size());
    }
}
