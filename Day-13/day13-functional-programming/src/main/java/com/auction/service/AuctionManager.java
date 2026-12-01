package com.auction.service;

import com.auction.model.Admin;
import com.auction.model.Auction;
import com.auction.model.ListingStatus;
import com.auction.model.Seller;

import java.time.LocalDateTime;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * Auction Listing and Moderation Manager implementing FR2 and FR3.
 *
 * Day 13 Functional Programming Enhancements:
 * - Reusable Predicate-based auction filtering (findAuctions).
 * - Method reference usage in getApprovedAuctions() -> findAuctions(Auction::isApproved).
 * - Function-based transformations (mapAuctions) and Consumer-based actions (processAuctions).
 * - Comparator sorting without anonymous inner classes.
 */
public class AuctionManager {

    // MASTER CATALOGUE: ArrayList stores all created auctions in creation order
    private final List<Auction> allAuctions = new ArrayList<>();

    // MODERATION QUEUE: ArrayDeque provides a FIFO moderation queue for pending listings
    private final Deque<Auction> pendingModerationQueue = new ArrayDeque<>();

    private int nextAuctionId = 1000;

    public AuctionManager() {
        seedSampleAuctions();
    }

    private void seedSampleAuctions() {
        Seller sellerRavi = new Seller(101, "ravi", "ravi123", "Ravi", "ravi@auction.com", "Ravi Electronics", 4.9);

        // 1. Approved listing
        Auction a1 = createListing(sellerRavi, "MacBook Pro M3", "Electronics", "16GB RAM, 512GB SSD Space Gray",
                120000.0, 140000.0, LocalDateTime.now(), LocalDateTime.now().plusDays(5));
        moderateListing(a1.getId(), "admin", true, "High demand genuine item approved.");

        // 2. Pending listing awaiting admin
        createListing(sellerRavi, "Sony WH-1000XM5 Headphones", "Electronics", "Active noise cancellation wireless headphones",
                18000.0, 22000.0, LocalDateTime.now(), LocalDateTime.now().plusDays(3));

        // 3. Rejected listing
        Auction a3 = createListing(sellerRavi, "Replica Luxury Watch", "Watches", "First copy designer watch",
                3000.0, 5000.0, LocalDateTime.now(), LocalDateTime.now().plusDays(2));
        moderateListing(a3.getId(), "admin", false, "Policy violation: counterfeit or replica goods not permitted.");
    }

    /**
     * FR2: Create Auction Listing (backwards-compatible 7-arg signature)
     */
    public synchronized Auction createListing(Seller seller, String productName, String description,
                                             double startingPrice, double reservePrice,
                                             LocalDateTime startTime, LocalDateTime endTime) {
        return createListing(seller, productName, "General", description, startingPrice, reservePrice, startTime, endTime);
    }

    /**
     * FR2: Create Auction Listing with explicit category.
     */
    public synchronized Auction createListing(Seller seller, String productName, String category, String description,
                                             double startingPrice, double reservePrice,
                                             LocalDateTime startTime, LocalDateTime endTime) {
        if (seller == null) {
            throw new IllegalArgumentException("Listing error: A valid seller is required.");
        }
        if (productName == null || productName.trim().isEmpty()) {
            throw new IllegalArgumentException("Listing error: Product name cannot be empty.");
        }
        if (startingPrice <= 0) {
            throw new IllegalArgumentException("Listing error: Starting price must be strictly positive (greater than 0).");
        }
        if (reservePrice < startingPrice) {
            throw new IllegalArgumentException("Listing error: Reserve price (INR " + reservePrice
                    + ") cannot be lower than starting price (INR " + startingPrice + ").");
        }
        if (startTime == null) {
            startTime = LocalDateTime.now();
        }
        if (endTime == null || !endTime.isAfter(startTime)) {
            throw new IllegalArgumentException("Listing error: Auction end time must be after the start time.");
        }

        int auctionId = ++nextAuctionId;
        Auction auction = new Auction(auctionId, productName.trim(), category, seller,
                startingPrice, reservePrice, startTime, endTime);
        if (description != null && !description.trim().isEmpty()) {
            auction.setDescription(description.trim());
        }

        // Listing begins in PENDING status
        auction.setStatus(ListingStatus.PENDING);

        // Add to master catalogue
        allAuctions.add(auction);

        // Add to FIFO pending moderation queue
        pendingModerationQueue.offer(auction);

        return auction;
    }

    /**
     * FR3: Admin Moderation
     * Allows an admin to approve or reject a listing by ID.
     * Prevents repeated moderation of already decided listings.
     */
    public synchronized boolean moderateListing(int auctionId, String adminUsername, boolean approve, String remarks) {
        Auction auction = findById(auctionId);
        if (auction == null) {
            throw new IllegalArgumentException("Moderation error: Auction with ID " + auctionId + " not found.");
        }

        // Business Rule: moderated listings cannot be moderated repeatedly
        if (auction.getStatus() != ListingStatus.PENDING) {
            throw new IllegalStateException("Moderation error: Auction #" + auctionId
                    + " has already been moderated with status '" + auction.getStatus().getDisplayLabel() + "'.");
        }

        auction.setStatus(approve ? ListingStatus.APPROVED : ListingStatus.REJECTED);
        auction.setModeratedBy(adminUsername != null ? adminUsername : "admin");
        auction.setModerationNote(remarks != null ? remarks.trim() : (approve ? "Approved by admin" : "Rejected by admin"));

        // Remove from pending queue
        pendingModerationQueue.removeIf(a -> a.getId() == auctionId);

        return true;
    }

    /**
     * Finds an auction by ID.
     */
    public Auction findById(int auctionId) {
        for (Auction a : allAuctions) {
            if (a.getId() == auctionId) {
                return a;
            }
        }
        return null;
    }

    /**
     * Returns all auctions (Master ArrayList snapshot).
     */
    public List<Auction> getAllAuctions() {
        return new ArrayList<>(allAuctions);
    }

    /**
     * Day 13: Filters auctions using a composable Predicate.
     */
    public synchronized List<Auction> findAuctions(Predicate<Auction> filter) {
        List<Auction> matches = new ArrayList<>();
        if (filter == null) {
            return matches;
        }
        for (Auction auction : allAuctions) {
            if (filter.test(auction)) {
                matches.add(auction);
            }
        }
        return matches;
    }

    /**
     * Returns approved active auctions available for bidding using method reference Auction::isApproved.
     */
    public List<Auction> getApprovedAuctions() {
        return findAuctions(Auction::isApproved);
    }

    /**
     * Day 13: Returns a sorted snapshot of auctions using a functional Comparator (lambda or method reference).
     */
    public synchronized List<Auction> getAuctionsSorted(Comparator<Auction> comparator) {
        List<Auction> sorted = new ArrayList<>(allAuctions);
        if (comparator != null) {
            sorted.sort(comparator);
        }
        return sorted;
    }

    /**
     * Day 13: Transforms matching auctions using a Function mapper.
     */
    public synchronized <R> List<R> mapAuctions(Predicate<Auction> filter, Function<Auction, R> mapper) {
        List<R> results = new ArrayList<>();
        if (filter == null || mapper == null) {
            return results;
        }
        for (Auction auction : allAuctions) {
            if (filter.test(auction)) {
                results.add(mapper.apply(auction));
            }
        }
        return results;
    }

    /**
     * Day 13: Processes matching auctions using a Consumer action.
     */
    public synchronized void processAuctions(Predicate<Auction> filter, Consumer<Auction> action) {
        if (filter == null || action == null) {
            return;
        }
        for (Auction auction : allAuctions) {
            if (filter.test(auction)) {
                action.accept(auction);
            }
        }
    }

    /**
     * Returns pending moderation auctions as a list snapshot.
     */
    public List<Auction> getPendingAuctions() {
        return new ArrayList<>(pendingModerationQueue);
    }

    /**
     * Returns the head of the FIFO pending queue without removing it.
     */
    public Auction peekNextPending() {
        return pendingModerationQueue.peek();
    }

    public int getPendingCount() {
        return pendingModerationQueue.size();
    }
}
