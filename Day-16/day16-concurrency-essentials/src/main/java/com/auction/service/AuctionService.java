package com.auction.service;

import com.auction.exception.AuctionNotFoundException;
import com.auction.exception.InvalidBidException;
import com.auction.model.AuctionItem;
import com.auction.model.Bidder;
import com.auction.strategy.BidValidationStrategy;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Supplier;

/**
 * AuctionService manages auction items and bid placement.
 *
 * Day 15 Optional Refactoring:
 * - findById() returns Optional<AuctionItem> instead of null.
 * - Added getItemOrThrow() using Optional.orElseThrow() with AuctionNotFoundException.
 */
public class AuctionService {

    // Depends on the @FunctionalInterface - works with OOP classes OR lambdas
    private final BidValidationStrategy validationStrategy;
    private final AuditService auditService;
    private final Consumer<String> notifier;
    private final List<AuctionItem> items = new ArrayList<>();

    public AuctionService(BidValidationStrategy validationStrategy) {
        this(validationStrategy, null, System.out::println);
    }

    public AuctionService(BidValidationStrategy validationStrategy, AuditService auditService) {
        this(validationStrategy, auditService, System.out::println);
    }

    public AuctionService(BidValidationStrategy validationStrategy, AuditService auditService,
                          Consumer<String> notifier) {
        this.validationStrategy = Objects.requireNonNull(validationStrategy, "validationStrategy cannot be null");
        this.auditService = auditService;
        this.notifier = notifier != null ? notifier : System.out::println;
    }

    /** Adds an auction item to the service. */
    public void addItem(AuctionItem item) {
        if (item != null) {
            items.add(item);
        }
    }

    /** Finds an item by its ID without returning null. */
    public Optional<AuctionItem> findById(int id) {
        return items.stream()
                .filter(item -> item.getId() == id)
                .findFirst();
    }

    /** Retrieves an item by ID or throws AuctionNotFoundException. */
    public AuctionItem getItemOrThrow(int id) {
        return findById(id).orElseThrow(() ->
                new AuctionNotFoundException("Auction item not found with ID: " + id));
    }

    /**
     * Day 13: Filters auction items using a Predicate.
     */
    public List<AuctionItem> findItems(Predicate<AuctionItem> filter) {
        if (filter == null) {
            return List.of();
        }
        return items.stream()
                .filter(filter)
                .toList();
    }

    /**
     * Day 13: Supplies a default AuctionItem using constructor reference.
     */
    public Supplier<AuctionItem> getDefaultItemSupplier() {
        return AuctionItem::new;
    }

    /**
     * Places a bid on an item with robust exception validation and auditing.
     *
     * @param itemId id of the auction item
     * @param bidder bidder placing the bid
     * @param bidAmount amount offered
     * @return true if accepted, false if rejected by strategy rules or missing item
     * @throws InvalidBidException if bidAmount <= 0
     * @throws IllegalArgumentException if bidder is null
     */
    public boolean placeBid(int itemId, Bidder bidder, double bidAmount) {
        boolean success = false;
        String auditDetail = "";

        try {
            // Business Rule: bid amount must be strictly positive
            if (bidAmount <= 0) {
                auditDetail = "Invalid bid amount rejected: " + bidAmount;
                throw new InvalidBidException(
                        "Bid amount must be strictly positive. Given: INR " + bidAmount
                );
            }

            if (bidder == null) {
                auditDetail = "Bid rejected: Bidder cannot be null.";
                throw new IllegalArgumentException("Bidder cannot be null.");
            }

            Optional<AuctionItem> itemOpt = findById(itemId);
            if (itemOpt.isEmpty()) {
                auditDetail = "Bid rejected: Item ID " + itemId + " not found.";
                notifier.accept("Bid rejected: item ID " + itemId + " not found.");
                return false;
            }
            AuctionItem item = itemOpt.get();

            // Delegate to strategy (concrete class or lambda)
            notifier.accept("Using strategy: " + validationStrategy.getStrategyName());
            boolean valid = validationStrategy.isValidBid(item, bidder, bidAmount);

            if (valid) {
                item.setCurrentBid(bidAmount);
                bidder.incrementBidCount();
                success = true;
                auditDetail = String.format("Bid accepted: INR %.2f on item %d (%s) by %s",
                        bidAmount, itemId, item.getProductName(), bidder.getName());
            } else {
                auditDetail = String.format("Bid rejected by strategy: INR %.2f on item %d (%s)",
                        bidAmount, itemId, item.getProductName());
            }

            return valid;

        } finally {
            // Auditing executed unconditionally whether an exception was thrown or bid accepted/rejected
            if (auditService != null) {
                auditService.log("PLACE_BID [Item " + itemId + "]", success, auditDetail);
            }
        }
    }

    /** Returns the name of the currently active validation strategy. */
    public String getActiveStrategyName() {
        return validationStrategy.getStrategyName();
    }

    public List<AuctionItem> getAllItems() {
        return new ArrayList<>(items);
    }
}
