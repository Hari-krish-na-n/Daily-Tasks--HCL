package com.auction.functional;

import java.util.Objects;

/**
 * Product model used in the Day 13 Functional Programming Filter Engine.
 * Represents an auction-listed or catalog product with category, price, and stock status.
 */
public class Product {

    private int productId;
    private String name;
    private String category;
    private double price;
    private boolean inStock;

    /**
     * Default no-arg constructor (also supports constructor reference Product::new).
     */
    public Product() {
        this(0, "Default Sample Product", "General", 1000.0, true);
    }

    public Product(int productId, String name, String category, double price, boolean inStock) {
        if (productId < 0) {
            throw new IllegalArgumentException("Product ID cannot be negative.");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Product name cannot be empty.");
        }
        if (category == null || category.trim().isEmpty()) {
            throw new IllegalArgumentException("Product category cannot be empty.");
        }
        if (price < 0) {
            throw new IllegalArgumentException("Product price cannot be negative.");
        }
        this.productId = productId;
        this.name = name.trim();
        this.category = category.trim();
        this.price = price;
        this.inStock = inStock;
    }

    public int getProductId() {
        return productId;
    }

    public void setProductId(int productId) {
        this.productId = productId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public boolean isInStock() {
        return inStock;
    }

    public void setInStock(boolean inStock) {
        this.inStock = inStock;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Product product = (Product) o;
        return productId == product.productId;
    }

    @Override
    public int hashCode() {
        return Objects.hash(productId);
    }

    @Override
    public String toString() {
        return String.format("Product[id=%d, name='%s', category='%s', price=INR %,.2f, inStock=%s]",
                productId, name, category, price, inStock);
    }
}
