package com.auction.ai;

import com.auction.ai.AuctionModels.AuctionRecord;
import com.auction.ai.AuctionModels.AuctionStatus;
import com.auction.ai.AuctionModels.BidRecord;
import com.auction.ai.AuctionModels.BidderSummary;
import com.auction.ai.AuctionModels.StatusSummary;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Day 23 - AI Stream Pipeline Validation Tests")
class ValidatedStreamPipelinesTest {

    private final ValidatedStreamPipelines validated = new ValidatedStreamPipelines();
    private final AiInitialStreamPipelines aiInitial = new AiInitialStreamPipelines();
    private final List<AuctionRecord> auctions = Day23StreamApp.sampleAuctions();
    private final List<BidRecord> bids = Day23StreamApp.sampleBids();
    private final LocalDateTime now = Day23StreamApp.REFERENCE_TIME;

    @Test
    @DisplayName("Pipeline 1: Excludes expired ACTIVE auctions and formats deterministically")
    void testPipeline1FilterActiveAuctions() {
        // Prove AI initial code wrongly included the expired auction (1002)
        assertEquals(4, aiInitial.filterActiveAuctionsInitial(auctions).size());

        List<String> active = validated.filterActiveAuctions(auctions, now);
        assertEquals(3, active.size());
        assertEquals("MacBook Pro M3 - Current Bid: INR 135,000.00", active.get(0));
        assertEquals("Rolex Oyster Watch - Current Bid: INR 240,000.00", active.get(1));
        assertEquals("Antique Brass Compass - Current Bid: INR 8,500.00", active.get(2));
    }

    @Test
    @DisplayName("Pipeline 1: Handles empty or null input safely without mutating source")
    void testPipeline1EmptyAndNull() {
        assertTrue(validated.filterActiveAuctions(null, now).isEmpty());
        assertTrue(validated.filterActiveAuctions(List.of(), now).isEmpty());
        assertEquals(6, auctions.size());
    }

    @Test
    @DisplayName("Pipeline 2: Ranks top 5 bidders descending, uses bidderId, handles <5 and ties")
    void testPipeline2TopFiveBidders() {
        // Prove AI initial code sorted ascending (Sneha 8500 was first!)
        List<BidderSummary> brokenTop = aiInitial.getTopFiveBiddersInitial(bids);
        assertEquals("Sneha", brokenTop.get(0).bidderName());

        // Corrected top 5 descending of 6 total bidders
        List<BidderSummary> top5 = validated.getTopFiveBidders(bids);
        assertEquals(5, top5.size());
        assertEquals(203, top5.get(0).bidderId());
        assertEquals(new BigDecimal("450000.00"), top5.get(0).totalBidAmount());
        assertEquals(202, top5.get(1).bidderId());
        assertEquals(new BigDecimal("360000.00"), top5.get(1).totalBidAmount());
        assertEquals(201, top5.get(2).bidderId());
        assertEquals(206, top5.get(3).bidderId());
        assertEquals(205, top5.get(4).bidderId());
    }

    @Test
    @DisplayName("Pipeline 2: Preserves distinct bidders with identical names, ties, and <5 inputs")
    void testPipeline2SameNameAndFewBidders() {
        List<BidRecord> tieAndSameName = List.of(
                new BidRecord(1, 1001, 301, "Arjun", new BigDecimal("5000.00"), now),
                new BidRecord(2, 1002, 302, "Arjun", new BigDecimal("5000.00"), now)
        );
        List<BidderSummary> result = validated.getTopFiveBidders(tieAndSameName);
        assertEquals(2, result.size());
        assertEquals(301, result.get(0).bidderId());
        assertEquals(302, result.get(1).bidderId());
        assertTrue(validated.getTopFiveBidders(List.of()).isEmpty());
    }

    @Test
    @DisplayName("Pipeline 3: Groups auctions by status with exact counts and BigDecimal totals")
    void testPipeline3AuctionSummary() {
        Map<AuctionStatus, StatusSummary> summary = validated.summarizeAuctionsByStatus(auctions);

        assertEquals(3, summary.size());
        assertEquals(4L, summary.get(AuctionStatus.ACTIVE).auctionCount());
        assertEquals(new BigDecimal("398500.00"), summary.get(AuctionStatus.ACTIVE).totalCurrentBidValue());

        assertEquals(1L, summary.get(AuctionStatus.CLOSED).auctionCount());
        assertEquals(new BigDecimal("46000.00"), summary.get(AuctionStatus.CLOSED).totalCurrentBidValue());

        assertEquals(1L, summary.get(AuctionStatus.PENDING).auctionCount());
        assertEquals(new BigDecimal("12000.00"), summary.get(AuctionStatus.PENDING).totalCurrentBidValue());

        assertTrue(validated.summarizeAuctionsByStatus(null).isEmpty());
    }
}
