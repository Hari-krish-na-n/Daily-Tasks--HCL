package com.auction.concurrency;

import java.util.Objects;

/**
 * Simulates external supplier API calls with realistic latency (1-2 seconds)
 * and clean interruption handling.
 */
public class SupplierService {

    public record SupplierQuote(
            String supplierName,
            String productName,
            double price,
            boolean fallback,
            String note
    ) {
        public String formattedSummary() {
            String tag = fallback ? " [FALLBACK]" : "";
            return String.format("%-10s | %-18s | INR %,10.2f%s (%s)",
                    supplierName, productName, price, tag, note);
        }
    }

    private final long supplierADelayMs;
    private final long supplierBDelayMs;
    private final long supplierCDelayMs;

    /**
     * Default constructor using realistic ~1.0s to 1.4s simulated API delays.
     */
    public SupplierService() {
        this(1100L, 1400L, 1200L);
    }

    /**
     * Parameterized constructor allowing fast deterministic delays in unit tests.
     */
    public SupplierService(long supplierADelayMs, long supplierBDelayMs, long supplierCDelayMs) {
        if (supplierADelayMs < 0 || supplierBDelayMs < 0 || supplierCDelayMs < 0) {
            throw new IllegalArgumentException("Simulated delays cannot be negative.");
        }
        this.supplierADelayMs = supplierADelayMs;
        this.supplierBDelayMs = supplierBDelayMs;
        this.supplierCDelayMs = supplierCDelayMs;
    }

    public SupplierQuote fetchFromSupplierA(String productName) {
        return fetchQuote("Supplier A", productName, 138500.0, supplierADelayMs, false);
    }

    public SupplierQuote fetchFromSupplierB(String productName, boolean simulateFailure) {
        return fetchQuote("Supplier B", productName, 134900.0, supplierBDelayMs, simulateFailure);
    }

    public SupplierQuote fetchFromSupplierC(String productName) {
        return fetchQuote("Supplier C", productName, 141200.0, supplierCDelayMs, false);
    }

    private SupplierQuote fetchQuote(String supplierName, String productName, double price,
                                     long delayMs, boolean simulateFailure) {
        Objects.requireNonNull(productName, "Product name cannot be null");
        try {
            Thread.sleep(delayMs);
        } catch (InterruptedException ex) {
            // Always restore the interrupt flag when catching InterruptedException
            Thread.currentThread().interrupt();
            throw new IllegalStateException(supplierName + " request was interrupted.", ex);
        }

        if (simulateFailure) {
            throw new IllegalStateException(supplierName + " API failed: 503 Service Unavailable");
        }

        SupplierQuote quote = new SupplierQuote(
                supplierName,
                productName,
                price,
                false,
                "Thread: " + Thread.currentThread().getName()
        );
        System.out.println("   -> " + quote.formattedSummary());
        return quote;
    }
}
