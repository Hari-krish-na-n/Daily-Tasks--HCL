package com.auction.streams;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

/**
 * Immutable Order record used in the Day 14 Streams API & Sales Analytics module.
 */
public class Order {

    private final String orderId;
    private final String customerId;
    private final List<String> products;
    private final String category;
    private final int quantity;
    private final double unitPrice;
    private final OrderStatus status;
    private final LocalDate orderDate;

    public Order(String orderId, String customerId, List<String> products, String category,
                 int quantity, double unitPrice, OrderStatus status, LocalDate orderDate) {
        if (orderId == null || orderId.trim().isEmpty()) {
            throw new IllegalArgumentException("Order ID cannot be empty.");
        }
        if (customerId == null || customerId.trim().isEmpty()) {
            throw new IllegalArgumentException("Customer ID cannot be empty.");
        }
        if (products == null || products.isEmpty()) {
            throw new IllegalArgumentException("Order must contain at least one product.");
        }
        if (category == null || category.trim().isEmpty()) {
            throw new IllegalArgumentException("Category cannot be empty.");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive.");
        }
        if (unitPrice < 0) {
            throw new IllegalArgumentException("Unit price cannot be negative.");
        }
        this.orderId = orderId.trim();
        this.customerId = customerId.trim();
        this.products = List.copyOf(products);
        this.category = category.trim();
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.status = Objects.requireNonNull(status, "Order status cannot be null");
        this.orderDate = Objects.requireNonNull(orderDate, "Order date cannot be null");
    }

    public String getOrderId() {
        return orderId;
    }

    public String getCustomerId() {
        return customerId;
    }

    public List<String> getProducts() {
        return products;
    }

    public String getPrimaryProduct() {
        return products.get(0);
    }

    public String getCategory() {
        return category;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public LocalDate getOrderDate() {
        return orderDate;
    }

    public double getOrderTotal() {
        return quantity * unitPrice;
    }

    public boolean isDelivered() {
        return status == OrderStatus.DELIVERED;
    }

    @Override
    public String toString() {
        return String.format("Order[%s, cust=%s, cat=%s, qty=%d, total=INR %,.2f, status=%s, date=%s]",
                orderId, customerId, category, quantity, getOrderTotal(), status, orderDate);
    }
}
