package com.auctionhub.fundamentals.entity;

import java.math.BigDecimal;

/**
 * Simple in-memory domain entity representing a featured AuctionHub lot
 * for the Day 26 Spring Boot fundamentals demonstration.
 */
public class AuctionSummary {

    private final Long id;
    private final String title;
    private final String category;
    private final BigDecimal currentBid;
    private final String status;

    public AuctionSummary(Long id, String title, String category, BigDecimal currentBid, String status) {
        this.id = id;
        this.title = title;
        this.category = category;
        this.currentBid = currentBid;
        this.status = status;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getCategory() {
        return category;
    }

    public BigDecimal getCurrentBid() {
        return currentBid;
    }

    public String getStatus() {
        return status;
    }
}
