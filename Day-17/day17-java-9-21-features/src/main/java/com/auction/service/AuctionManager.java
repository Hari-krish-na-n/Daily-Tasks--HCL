package com.auction.service;

import com.auction.exception.AuctionNotFoundException;
import com.auction.model.Auction;
import com.auction.model.ListingStatus;
import com.auction.model.Seller;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * Auction Listing and Moderation Manager implementing FR2 and FR3.
 *
 * Day 15 Enhancements:
 * - findById() and peekNextPending() return Optional<Auction> instead of null.
 * - moderateListing() uses Optional.orElseThrow() with AuctionNotFoundException.
 * - Uses injectable java.time.Clock for predictable date/time evaluation.
 */
public class AuctionManager {

    /** Immutable predefined auction categories using Set.of(). */
    public static final Set<String> SUPPORTED_CATEGORIES =
            Set.of("General", "Electronics", "Watches", "Collectibles", "Home", "Books");

    // MASTER CATALOGUE: ArrayList stores all created auctions in creation order
    private final List<Auction> allAuctions = new ArrayList<>();

    // MODERATION QUEUE: ArrayDeque provides a FIFO moderation queue for pending listings
    private final Deque<Auction> pendingModerationQueue = new ArrayDeque<>();

    private final Clock clock;
    private int nextAuctionId = 1000;

    public AuctionManager() {
        this(Clock.systemDefaultZone());
    }

    public AuctionManager(Clock clock) {
        this.clock = Objects.requireNonNull(clock, "Clock cannot be null");
        seedSampleAuctions();
    }

    private void seedSampleAuctions() {
        Seller sellerRavi = new Seller(101, "ravi", "ravi123", "Ravi", "ravi@auction.com", "Ravi Electronics", 4.9);
        LocalDateTime now = LocalDateTime.now(clock);

        // 1. Approved listing
        Auction a1 = createListing(sellerRavi, "MacBook Pro M3", "Electronics", "16GB RAM, 512GB SSD Space Gray",
                120000.0, 140000.0, now, now.plusDays(5));
        moderateListing(a1.getId(), "admin", true, "High demand genuine item approved.");

        // 2. Pending listing awaiting admin
        createListing(sellerRavi, "Sony WH-1000XM5 Headphones", "Electronics", "Active noise cancellation wireless headphones",
                18000.0, 22000.0, now, now.plusDays(3));

        // 3. Rejected listing
        Auction a3 = createListing(sellerRavi, "Replica Luxury Watch", "Watches", "First copy designer watch",
                3000.0, 5000.0, now, now.plusDays(2));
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
        if (productName == null || productName.isBlank()) {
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
            startTime = LocalDateTime.now(clock);
        }
        if (endTime == null || !endTime.isAfter(startTime)) {
            throw new IllegalArgumentException("Listing error: Auction end time must be after the start time.");
        }

        int auctionId = ++nextAuctionId;
        Auction auction = new Auction(auctionId, productName.strip(), category, seller,
                startingPrice, reservePrice, startTime, endTime);
        if (description != null && !description.isBlank()) {
            auction.setDescription(description.strip());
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
     * Uses Optional.orElseThrow() when the auction does not exist.
     */
    public synchronized boolean moderateListing(int auctionId, String adminUsername, boolean approve, String remarks) {
        Auction auction = findById(auctionId)
                .orElseThrow(() -> new AuctionNotFoundException(auctionId));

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
     * Finds an auction by ID without ever returning null.
     */
    public synchronized Optional<Auction> findById(int auctionId) {
        return allAuctions.stream()
                .filter(a -> a.getId() == auctionId)
                .findFirst();
    }

    /**
     * Returns all auctions (Master ArrayList snapshot).
     */
    public synchronized List<Auction> getAllAuctions() {
        return new ArrayList<>(allAuctions);
    }

    /**
     * Day 13/14: Filters auctions using a composable Predicate over a Stream.
     */
    public synchronized List<Auction> findAuctions(Predicate<Auction> filter) {
        if (filter == null) {
            return List.of();
        }
        return allAuctions.stream()
                .filter(filter)
                .toList();
    }

    /**
     * Returns approved auctions available for bidding using method reference Auction::isApproved.
     */
    public List<Auction> getApprovedAuctions() {
        return findAuctions(Auction::isApproved);
    }

    /**
     * Day 15: Returns currently active approved auctions according to the configured Clock.
     */
    public synchronized List<Auction> getActiveAuctions() {
        LocalDateTime now = LocalDateTime.now(clock);
        return allAuctions.stream()
                .filter(a -> a.isActiveAt(now))
                .toList();
    }

    /**
     * Day 13/14: Returns a sorted snapshot of auctions using Stream.sorted().
     */
    public synchronized List<Auction> getAuctionsSorted(Comparator<Auction> comparator) {
        if (comparator == null) {
            return new ArrayList<>(allAuctions);
        }
        return allAuctions.stream()
                .sorted(comparator)
                .toList();
    }

    /**
     * Day 13/14: Transforms matching auctions using Stream filter + map.
     */
    public synchronized <R> List<R> mapAuctions(Predicate<Auction> filter, Function<Auction, R> mapper) {
        if (filter == null || mapper == null) {
            return List.of();
        }
        return allAuctions.stream()
                .filter(filter)
                .map(mapper)
                .toList();
    }

    /**
     * Day 13: Processes matching auctions using a Consumer action.
     */
    public synchronized void processAuctions(Predicate<Auction> filter, Consumer<Auction> action) {
        if (filter == null || action == null) {
            return;
        }
        allAuctions.stream()
                .filter(filter)
                .forEach(action);
    }

    /**
     * Returns pending moderation auctions as a list snapshot.
     */
    public synchronized List<Auction> getPendingAuctions() {
        return new ArrayList<>(pendingModerationQueue);
    }

    /**
     * Returns the head of the FIFO pending queue wrapped in Optional (never returns null).
     */
    public synchronized Optional<Auction> peekNextPending() {
        return Optional.ofNullable(pendingModerationQueue.peek());
    }

    public synchronized int getPendingCount() {
        return pendingModerationQueue.size();
    }
}
