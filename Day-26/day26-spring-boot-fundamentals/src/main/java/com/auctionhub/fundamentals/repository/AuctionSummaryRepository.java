package com.auctionhub.fundamentals.repository;

import com.auctionhub.fundamentals.entity.AuctionSummary;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

/**
 * Lightweight in-memory repository for Day 26 layered architecture demonstration.
 */
@Repository
public class AuctionSummaryRepository {

    private final List<AuctionSummary> sampleSummaries = List.of(
            new AuctionSummary(101L, "1968 Vintage Chronometer Watch", "Timepieces", new BigDecimal("85000.00"), "LIVE"),
            new AuctionSummary(102L, "Antique Tanjore Gold Leaf Painting", "Fine Art", new BigDecimal("140000.00"), "UPCOMING")
    );

    public List<AuctionSummary> findAll() {
        return sampleSummaries;
    }
}
