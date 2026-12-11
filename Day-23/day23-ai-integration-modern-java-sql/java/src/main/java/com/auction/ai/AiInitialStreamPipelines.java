package com.auction.ai;

import com.auction.ai.AuctionModels.AuctionRecord;
import com.auction.ai.AuctionModels.AuctionStatus;
import com.auction.ai.AuctionModels.BidRecord;
import com.auction.ai.AuctionModels.BidderSummary;
import com.auction.ai.AuctionModels.StatusSummary;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Preserves the initial AI-generated Stream pipelines BEFORE critical review.
 * Kept for transparent comparison and JUnit verification of identified defects.
 */
public class AiInitialStreamPipelines {

    /**
     * AI Pipeline 1 (Initial - Has Defects):
     * - Checks only status == ACTIVE and omits the endTime > now expiry filter.
     * - Mutates external ArrayList inside forEach instead of collecting with .toList().
     */
    public List<String> filterActiveAuctionsInitial(List<AuctionRecord> auctions) {
        List<String> output = new ArrayList<>();
        auctions.stream()
                .filter(a -> a.status() == AuctionStatus.ACTIVE)
                .map(a -> a.title() + " - " + a.currentBid())
                .forEach(output::add);
        return output;
    }

    /**
     * AI Pipeline 2 (Initial - Has Defects):
     * - Groups by bidderName instead of unique bidderId (merges distinct bidders with same name).
     * - Uses parallelStream().forEach() into unsynchronized HashMap (race condition).
     * - Converts BigDecimal to double and sorts ASCENDING instead of DESCENDING!
     */
    public List<BidderSummary> getTopFiveBiddersInitial(List<BidRecord> bids) {
        Map<String, Double> totals = new HashMap<>();
        bids.parallelStream().forEach(b ->
                totals.merge(b.bidderName(), b.amount().doubleValue(), Double::sum));

        return totals.entrySet().stream()
                .sorted(Map.Entry.comparingByValue()) // Defect: ascending order returns lowest bidders!
                .limit(5)
                .map(e -> new BidderSummary(0, e.getKey(), 0L, BigDecimal.valueOf(e.getValue())))
                .toList();
    }

    /**
     * AI Pipeline 3 (Initial - Reviewed & Verified Correct Core Logic, Minor Format Improvement):
     * - Uses groupingBy(AuctionRecord::status) cleanly and accumulates BigDecimal accurately.
     * - Verified to produce exact counts and totals on valid non-null inputs.
     */
    public Map<AuctionStatus, StatusSummary> summarizeByStatusInitial(List<AuctionRecord> auctions) {
        return auctions.stream()
                .collect(Collectors.groupingBy(
                        AuctionRecord::status,
                        Collectors.collectingAndThen(
                                Collectors.toList(),
                                list -> new StatusSummary(
                                        list.get(0).status(),
                                        list.size(),
                                        list.stream()
                                                .map(AuctionRecord::currentBid)
                                                .reduce(BigDecimal.ZERO, BigDecimal::add)
                                )
                        )
                ));
    }

    /** Utility unused except illustrating non-deterministic LocalDateTime.now() pitfall noted in AI review. */
    @SuppressWarnings("unused")
    private boolean isNotEndedUsingSystemClock(AuctionRecord a) {
        return a.endTime().isAfter(LocalDateTime.now());
    }
}
