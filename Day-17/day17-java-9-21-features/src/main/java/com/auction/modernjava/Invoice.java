package com.auction.modernjava;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Immutable Invoice record demonstrating Java Records as concise DTO/value carriers.
 * Automatically generates constructor, accessors, equals(), hashCode(), and toString().
 */
public record Invoice(
        String invoiceNumber,
        String customerName,
        LocalDate invoiceDate,
        String itemDescription,
        int quantity,
        double unitPrice,
        InvoiceStatus status
) {
    /**
     * Compact constructor validating fields and cleaning strings with strip()/isBlank().
     */
    public Invoice {
        if (invoiceNumber == null || invoiceNumber.isBlank()) {
            throw new IllegalArgumentException("Invoice number cannot be blank.");
        }
        if (customerName == null || customerName.isBlank()) {
            throw new IllegalArgumentException("Customer name cannot be blank.");
        }
        if (itemDescription == null || itemDescription.isBlank()) {
            throw new IllegalArgumentException("Item description cannot be blank.");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive. Given: " + quantity);
        }
        if (unitPrice <= 0) {
            throw new IllegalArgumentException("Unit price must be positive. Given: " + unitPrice);
        }
        invoiceNumber = invoiceNumber.strip();
        customerName = customerName.strip();
        itemDescription = itemDescription.strip();
        invoiceDate = Objects.requireNonNull(invoiceDate, "Invoice date cannot be null");
        status = Objects.requireNonNull(status, "Invoice status cannot be null");
    }

    public double totalAmount() {
        return quantity * unitPrice;
    }
}
