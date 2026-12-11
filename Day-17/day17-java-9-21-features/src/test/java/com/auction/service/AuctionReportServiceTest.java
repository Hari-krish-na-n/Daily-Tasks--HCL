package com.auction.service;

import com.auction.model.Auction;
import com.auction.model.Bid;
import com.auction.model.ListingStatus;
import com.auction.model.Seller;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.DoubleSummaryStatistics;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Day 14 - AuctionReportService & Stream-Refactored Services Tests")
public class AuctionReportServiceTest {

    private AuctionReportService reportService;
    private List<Auction> auctions;
    private List<Bid> bids;
    private LocalDateTime now;

    @BeforeEach
    void setUp() {
        reportService = new AuctionReportService();
        now = LocalDateTime.of(2026, 12, 1, 12, 0);

        Seller seller1 = new Seller(101, "ravi", "pass", "Ravi", "ravi@auction.com", "Ravi Store", 4.9);
        Seller seller2 = new Seller(102, "priya", "pass", "Priya", "priya@auction.com", "Priya Antiques", 4.8);

        Auction a1 = new Auction(1, "MacBook Pro", "Electronics", seller1, 100000.0, 120000.0,
                now.minusHours(2), now.plusDays(2));
        a1.setStatus(ListingStatus.APPROVED);
        a1.setCurrentBid(135000.0);

        Auction a2 = new Auction(2, "Rolex Watch", "Watches", seller2, 200000.0, 250000.0,
                now.minusHours(2), now.plusDays(3));
        a2.setStatus(ListingStatus.APPROVED);
        a2.setCurrentBid(240000.0);

        Auction a3 = new Auction(3, "Headphones", "Electronics", seller1, 15000.0, 18000.0,
                now.minusHours(2), now.plusDays(1));
        a3.setStatus(ListingStatus.PENDING);

        Auction a4 = new Auction(4, "Expired Camera", "Electronics", seller2, 40000.0, 45000.0,
                now.minusDays(3), now.minusHours(1));
        a4.setStatus(ListingStatus.CLOSED);
        a4.setCurrentBid(46000.0);

        auctions = List.of(a1, a2, a3, a4);

        bids = List.of(
                new Bid(11, 1, 201, "Krishna", 120000.0, now.minusMinutes(30), false),
                new Bid(12, 1, 202, "Meera", 135000.0, now.minusMinutes(20), true),
                new Bid(13, 2, 202, "Meera", 240000.0, now.minusMinutes(10), false),
                new Bid(14, 4, 203, "Arjun", 46000.0, now.minusDays(1), false)
        );
    }

    @Test
    @DisplayName("Active and approved auction filtering")
    void testActiveAndApprovedAuctions() {
        List<Auction> approved = reportService.getApprovedAuctions(auctions);
        assertEquals(2, approved.size());

        List<Auction> active = reportService.getActiveAuctions(auctions, now);
        assertEquals(2, active.size());
    }

    @Test
    @DisplayName("Sort auctions by highest current bid descending")
    void testSortByHighestBidDesc() {
        List<Auction> sorted = reportService.getAuctionsSortedByHighestBidDesc(auctions);
        assertEquals(2, sorted.get(0).getId()); // 240k
        assertEquals(1, sorted.get(1).getId()); // 135k
        assertEquals(4, sorted.get(2).getId()); // 46k
        assertEquals(3, sorted.get(3).getId()); // 15k
    }

    @Test
    @DisplayName("Group auctions by category and by status, and count bids per auction")
    void testGroupingAndBidCounts() {
        Map<String, List<Auction>> byCategory = reportService.groupAuctionsByCategory(auctions);
        assertEquals(3, byCategory.get("Electronics").size());
        assertEquals(1, byCategory.get("Watches").size());

        Map<ListingStatus, List<Auction>> byStatus = reportService.groupAuctionsByStatus(auctions);
        assertEquals(2, byStatus.get(ListingStatus.APPROVED).size());
        assertEquals(1, byStatus.get(ListingStatus.PENDING).size());
        assertEquals(1, byStatus.get(ListingStatus.CLOSED).size());

        Map<Integer, Long> bidCounts = reportService.getBidCountsByAuction(bids);
        assertEquals(2L, bidCounts.get(1));
        assertEquals(1L, bidCounts.get(2));
        assertEquals(1L, bidCounts.get(4));
    }

    @Test
    @DisplayName("Calculate total auction value and summary statistics")
    void testTotalAuctionValueAndStats() {
        double total = reportService.calculateTotalAuctionValue(auctions);
        assertEquals(436000.0, total, 0.001); // 135k + 240k + 15k + 46k

        DoubleSummaryStatistics stats = reportService.getAuctionValueStatistics(auctions);
        assertEquals(4L, stats.getCount());
        assertEquals(240000.0, stats.getMax(), 0.001);
        assertEquals(15000.0, stats.getMin(), 0.001);
    }

    @Test
    @DisplayName("Top bidders and bidder activity report")
    void testTopBiddersAndActivityReport() {
        List<AuctionReportService.BidderActivitySummary> report = reportService.generateBidderActivityReport(bids);
        assertEquals(3, report.size());

        AuctionReportService.BidderActivitySummary top = report.get(0);
        assertEquals("Meera", top.bidderName());
        assertEquals(2L, top.totalBids());
        assertEquals(1L, top.proxyBids());
        assertEquals(375000.0, top.totalBidVolume(), 0.001);
        assertEquals(240000.0, top.highestSingleBid(), 0.001);
        assertEquals(2L, top.auctionsParticipated());

        assertEquals(2, reportService.getTopBidders(bids, 2).size());
    }

    @Test
    @DisplayName("Seller-wise auction summaries aggregate listings, approved, closed, and total value")
    void testSellerSummaries() {
        List<AuctionReportService.SellerAuctionSummary> summaries = reportService.generateSellerSummaries(auctions);
        assertEquals(2, summaries.size());

        AuctionReportService.SellerAuctionSummary priya = summaries.get(0);
        assertEquals("Priya", priya.sellerName());
        assertEquals(2L, priya.totalListings());
        assertEquals(1L, priya.approvedCount());
        assertEquals(1L, priya.closedCount());
        assertEquals(286000.0, priya.totalCurrentValue(), 0.001);
    }

    @Test
    @DisplayName("Day 23 Improvement - Active auction display summaries and BigDecimal status totals")
    void testDay23ActiveDisplayAndStatusSummaries() {
        List<String> display = reportService.getActiveAuctionDisplaySummaries(auctions, now);
        assertEquals(List.of(
                "MacBook Pro - Current Bid: INR 135,000.00",
                "Rolex Watch - Current Bid: INR 240,000.00"
        ), display);

        Map<ListingStatus, AuctionReportService.StatusAuctionSummary> byStatus =
                reportService.summarizeAuctionsByStatus(auctions);
        assertEquals(2L, byStatus.get(ListingStatus.APPROVED).auctionCount());
        assertEquals(new BigDecimal("375000.00"), byStatus.get(ListingStatus.APPROVED).totalCurrentBidValue());
        assertEquals(1L, byStatus.get(ListingStatus.PENDING).auctionCount());
        assertEquals(new BigDecimal("15000.00"), byStatus.get(ListingStatus.PENDING).totalCurrentBidValue());
        assertEquals(1L, byStatus.get(ListingStatus.CLOSED).auctionCount());
        assertEquals(new BigDecimal("46000.00"), byStatus.get(ListingStatus.CLOSED).totalCurrentBidValue());
    }
}
