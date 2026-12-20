package com.auctionhub.day29.product.model;

import java.math.BigDecimal;

/**
 * Educational in-memory Product model linked to Category via categoryId.
 */
public class Product {

    private Long id;
    private Long categoryId;
    private String name;
    private String description;
    private BigDecimal startingPrice;
    private String category;
    private String status;

    public Product(Long id, Long categoryId, String name, String description,
                   BigDecimal startingPrice, String category, String status) {
        this.id = id;
        this.categoryId = categoryId;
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

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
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
