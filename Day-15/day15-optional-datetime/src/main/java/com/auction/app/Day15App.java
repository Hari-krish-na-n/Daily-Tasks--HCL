package com.auction.app;

import com.auction.demo.OptionalAndDateTimeDemo;
import com.auction.exception.AuctionNotFoundException;
import com.auction.exception.BidderNotFoundException;
import com.auction.model.Auction;
import com.auction.model.AuctionCloseResult;
import com.auction.model.Bid;
import com.auction.model.BidResult;
import com.auction.model.Bidder;
import com.auction.model.ListingStatus;
import com.auction.model.Seller;
import com.auction.repository.BidRepository;
import com.auction.repository.CrudRepository;
import com.auction.repository.InMemoryBidRepository;
import com.auction.repository.InMemoryRepository;
import com.auction.service.AuctionFulfillmentService;
import com.auction.service.AuctionManager;
import com.auction.service.AuthService;
import com.auction.service.BiddingService;
import com.auction.service.SubscriptionCalculator;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneId;

/**
 * Day 15 Main Application: Optional & java.time in the Online Auction System.
 */
public class Day15App {

    public static void main(String[] args) {
        System.out.println("=================================================================");
        System.out.println("     ONLINE AUCTION SYSTEM - DAY 15: OPTIONAL & DATE/TIME");
        System.out.println("=================================================================");

        // Part 1: Optional patterns and SubscriptionCalculator demos
        OptionalAndDateTimeDemo.runAllDemos();

        // Part 2: End-to-end Auction workflow using Optional & java.time
        runAuctionSystemDay15Demo();
    }

    public static void runAuctionSystemDay15Demo() {
        System.out.println("\n--- C. Online Auction System (Optional & java.time Integration) ---");

        AuthService authService = new AuthService();
        AuctionManager auctionManager = new AuctionManager();
        BiddingService biddingService = new BiddingService();
        SubscriptionCalculator subscriptionCalculator = new SubscriptionCalculator();

        // 1. Optional lookup on Seller & Subscription Expiry
        Seller ravi = authService.getSellerOrThrow(102);
        System.out.println("   1. Seller loaded via getSellerOrThrow(102): " + ravi.getName()
                + " | Subscription: " + subscriptionCalculator.calculateDaysRemaining(ravi.getSubscriptionExpiryDate()).message());

        // 2. Active auction check and remaining Duration
        Auction macbook = auctionManager.findById(1001)
                .orElseThrow(() -> new AuctionNotFoundException(1001));
        LocalDateTime now = LocalDateTime.now();
        Duration remaining = macbook.getRemainingDuration(now);
        System.out.println("   2. Auction #1001 active? " + macbook.isActiveAt(now)
                + " | Time remaining: " + remaining.toHours() + " hours"
                + " | Ends (IST): " + macbook.getEndTimeZoned(ZoneId.of("Asia/Kolkata")).format(SubscriptionCalculator.FORMAT_ZONED));

        // 3. Bidding + Anti-sniping + Optional highest bid
        biddingService.registerAuction(macbook);
        Bidder krishna = authService.getBidderOrThrow(103);
        BidResult bidResult = biddingService.placeBid(1001, krishna, 125000.0);
        System.out.println("   3. Bid placed via Clock: " + bidResult);

        // 4. Optional error handling when bidder ID is missing
        try {
            authService.getBidderOrThrow(999);
        } catch (BidderNotFoundException ex) {
            System.out.println("   4. Missing bidder handled safely: " + ex.getMessage());
        }

        // 5. Fulfillment closing with Optional<Bid> from BidRepository
        CrudRepository<Auction, Integer> auctionRepo = new InMemoryRepository<>(Auction::getId);
        BidRepository bidRepo = new InMemoryBidRepository();
        Auction closedCandidate = new Auction(2001, "Vintage Camera", "Electronics", ravi,
                10000.0, 12000.0, now.minusHours(2), now.minusMinutes(5));
        closedCandidate.setStatus(ListingStatus.APPROVED);
        auctionRepo.save(closedCandidate);
        bidRepo.save(new Bid(9001, 2001, krishna.getId(), krishna.getName(), 13500.0, now.minusMinutes(10)));

        AuctionFulfillmentService fulfillmentService = new AuctionFulfillmentService(auctionRepo, bidRepo);
        AuctionCloseResult closeResult = fulfillmentService.closeAuction(2001, now);
        System.out.println("   5. Auction closed using Optional<Bid>: " + closeResult);
    }
}
