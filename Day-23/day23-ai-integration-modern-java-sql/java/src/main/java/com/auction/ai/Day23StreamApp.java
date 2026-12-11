package com.auction.ai;

import com.auction.ai.AuctionModels.AuctionRecord;
import com.auction.ai.AuctionModels.AuctionStatus;
import com.auction.ai.AuctionModels.BidRecord;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Runs Day 23 deterministic Stream pipeline demonstrations comparing AI initial output vs validated code.
 */
public class Day23StreamApp {

    public static final LocalDateTime REFERENCE_TIME = LocalDateTime.of(2026, 12, 11, 12, 0);

    public static List<AuctionRecord> sampleAuctions() {
        return List.of(
                new AuctionRecord(1001, 101, "Ravi Kumar", "MacBook Pro M3",
                        AuctionStatus.ACTIVE, new BigDecimal("100000.00"), new BigDecimal("135000.00"),
                        LocalDateTime.of(2026, 12, 11, 10, 0), LocalDateTime.of(2026, 12, 12, 12, 0)),
                new AuctionRecord(1002, 101, "Ravi Kumar", "Sony WH-1000XM5",
                        AuctionStatus.ACTIVE, new BigDecimal("15000.00"), new BigDecimal("15000.00"),
                        LocalDateTime.of(2026, 12, 11, 10, 0), LocalDateTime.of(2026, 12, 11, 11, 0)), // Expired!
                new AuctionRecord(1003, 102, "Priya Nair", "Rolex Oyster Watch",
                        AuctionStatus.ACTIVE, new BigDecimal("200000.00"), new BigDecimal("240000.00"),
                        LocalDateTime.of(2026, 12, 11, 9, 0), LocalDateTime.of(2026, 12, 13, 18, 0)),
                new AuctionRecord(1004, 102, "Priya Nair", "Antique Brass Compass",
                        AuctionStatus.ACTIVE, new BigDecimal("8000.00"), new BigDecimal("8500.00"),
                        LocalDateTime.of(2026, 12, 11, 11, 0), LocalDateTime.of(2026, 12, 14, 15, 0)),
                new AuctionRecord(1005, 101, "Ravi Kumar", "Vintage Film Camera",
                        AuctionStatus.CLOSED, new BigDecimal("40000.00"), new BigDecimal("46000.00"),
                        LocalDateTime.of(2026, 12, 8, 9, 0), LocalDateTime.of(2026, 12, 10, 18, 0)),
                new AuctionRecord(1006, 103, "Karthik Rao", "Collector Mechanical Keyboard",
                        AuctionStatus.PENDING, new BigDecimal("12000.00"), new BigDecimal("12000.00"),
                        LocalDateTime.of(2026, 12, 12, 9, 0), LocalDateTime.of(2026, 12, 15, 9, 0))
        );
    }

    public static List<BidRecord> sampleBids() {
        return List.of(
                new BidRecord(5001, 1001, 201, "Krishna", new BigDecimal("120000.00"), LocalDateTime.of(2026, 12, 11, 10, 15)),
                new BidRecord(5002, 1001, 202, "Meera", new BigDecimal("135000.00"), LocalDateTime.of(2026, 12, 11, 10, 30)),
                new BidRecord(5003, 1003, 203, "Arjun", new BigDecimal("210000.00"), LocalDateTime.of(2026, 12, 11, 9, 20)),
                new BidRecord(5004, 1003, 202, "Meera", new BigDecimal("225000.00"), LocalDateTime.of(2026, 12, 11, 9, 45)),
                new BidRecord(5005, 1003, 203, "Arjun", new BigDecimal("240000.00"), LocalDateTime.of(2026, 12, 11, 10, 10)),
                new BidRecord(5006, 1004, 204, "Sneha", new BigDecimal("8500.00"), LocalDateTime.of(2026, 12, 11, 11, 15)),
                new BidRecord(5007, 1005, 205, "Vikram", new BigDecimal("42000.00"), LocalDateTime.of(2026, 12, 10, 16, 0)),
                new BidRecord(5008, 1005, 206, "Ananya", new BigDecimal("46000.00"), LocalDateTime.of(2026, 12, 10, 17, 30))
        );
    }

    public static void main(String[] args) {
        var auctions = sampleAuctions();
        var bids = sampleBids();
        var aiInitial = new AiInitialStreamPipelines();
        var validated = new ValidatedStreamPipelines();

        System.out.println("=== Pipeline 1: Active & Unexpired Auctions (Ref: " + REFERENCE_TIME + ") ===");
        System.out.println("AI Initial Count : " + aiInitial.filterActiveAuctionsInitial(auctions).size()
                + " (BUG: includes expired auction 1002)");
        System.out.println("Corrected Count  : " + validated.filterActiveAuctions(auctions, REFERENCE_TIME).size());
        validated.filterActiveAuctions(auctions, REFERENCE_TIME).forEach(line -> System.out.println("  - " + line));

        System.out.println("\n=== Pipeline 2: Top 5 Bidders ===");
        System.out.println("AI Initial #1 (BUG ascending): " + aiInitial.getTopFiveBiddersInitial(bids).get(0));
        validated.getTopFiveBidders(bids).forEach(b ->
                System.out.printf("  - #%d %s (%d bids): INR %,.2f%n",
                        b.bidderId(), b.bidderName(), b.bidCount(), b.totalBidAmount()));

        System.out.println("\n=== Pipeline 3: Auction Summary by Status ===");
        validated.formatStatusSummaryLines(auctions).forEach(line -> System.out.println("  - " + line));
    }
}
