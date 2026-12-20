package com.auctionhub.day28.product.model;

import java.math.BigDecimal;

/**
 * Educational in-memory Product model for Day 28 AuctionHub Product API exercise.
 * Kept intentionally separate from the production database-backed AuctionHub backend.
 */
public class Product {

    private Long id;
    private String name;
    private String description;
    private BigDecimal startingPrice;
    private String category;
    private String status;

    public Product(Long id, String name, String description,
                   BigDecimal startingPrice, String category, String status) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.startingPrice = startingPrice;
        this.category = category;
        this.status = status;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getStartingPrice() {
        return startingPrice;
    }

    public void setStartingPrice(BigDecimal startingPrice) {
        this.startingPrice = startingPrice;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
