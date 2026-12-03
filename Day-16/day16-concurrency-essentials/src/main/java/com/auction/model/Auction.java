package com.auction.model;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Objects;

/**
 * Auction entity in the Online Auction System.
 * Extends BaseEntity to inherit id, createdAt, and updatedAt.
 *
 * Day 15 Date/Time Enhancements:
 * - Validates that endTime is strictly after startTime.
 * - Uses java.time.Duration, ZonedDateTime, and Instant for remaining time and timezone-safe comparisons.
 */
public class Auction extends BaseEntity implements Comparable<Auction> {

    private String productName;
    private String category;
    private String description;
    private Seller seller;
    private double startingPrice;
    private double reservePrice;
    private double currentBid;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private ListingStatus status;
    private String moderationNote;
    private String moderatedBy;

    // Default constructor
    public Auction() {
        this(0, "Unnamed Auction", "General", null, 0.0, 0.0,
                LocalDateTime.now(), LocalDateTime.now().plusDays(7));
    }

    // Common constructor for seller listing creation (backwards-compatible)
    public Auction(int id, String productName, Seller seller,
                   double startingPrice, double reservePrice,
                   LocalDateTime startTime, LocalDateTime endTime) {
        this(id, productName, "General", seller, startingPrice, reservePrice, startTime, endTime);
    }

    // Full constructor including category
    public Auction(int id, String productName, String category, Seller seller,
                   double startingPrice, double reservePrice,
                   LocalDateTime startTime, LocalDateTime endTime) {
        super(id);
        LocalDateTime resolvedStart = startTime != null ? startTime : LocalDateTime.now();
        LocalDateTime resolvedEnd = endTime != null ? endTime : resolvedStart.plusDays(7);
        if (!resolvedEnd.isAfter(resolvedStart)) {
            throw new IllegalArgumentException("Auction end time (" + resolvedEnd
                    + ") must be strictly after start time (" + resolvedStart + ").");
        }
        this.productName = productName;
        this.category = (category != null && !category.trim().isEmpty()) ? category.trim() : "General";
        this.description = productName;
        this.seller = seller;
        this.startingPrice = startingPrice;
        this.reservePrice = reservePrice;
        this.currentBid = startingPrice;
        this.startTime = resolvedStart;
        this.endTime = resolvedEnd;
        // FR2 requirement: newly submitted listings start in PENDING state
        this.status = ListingStatus.PENDING;
        this.moderationNote = "Awaiting review";
        this.moderatedBy = "Unmoderated";
    }

    public String getProductName() {
        return productName;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        if (category != null && !category.trim().isEmpty()) {
            this.category = category.trim();
            markUpdated();
        }
    }

    public void setProductName(String productName) {
        if (productName != null && !productName.trim().isEmpty()) {
            this.productName = productName;
            markUpdated();
        }
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
        markUpdated();
    }

    public Seller getSeller() {
        return seller;
    }

    public void setSeller(Seller seller) {
        this.seller = seller;
        markUpdated();
    }

    public double getStartingPrice() {
        return startingPrice;
    }

    public void setStartingPrice(double startingPrice) {
        if (startingPrice >= 0) {
            this.startingPrice = startingPrice;
            markUpdated();
        }
    }

    public double getReservePrice() {
        return reservePrice;
    }

    public void setReservePrice(double reservePrice) {
        if (reservePrice >= 0) {
            this.reservePrice = reservePrice;
            markUpdated();
        }
    }

    public double getCurrentBid() {
        return currentBid;
    }

    public void setCurrentBid(double currentBid) {
        if (currentBid >= this.currentBid) {
            this.currentBid = currentBid;
            markUpdated();
        }
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalDateTime startTime) {
        Objects.requireNonNull(startTime, "Start time cannot be null.");
        if (this.endTime != null && !this.endTime.isAfter(startTime)) {
            throw new IllegalArgumentException("Auction start time must be before end time.");
        }
        this.startTime = startTime;
        markUpdated();
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalDateTime endTime) {
        Objects.requireNonNull(endTime, "End time cannot be null.");
        if (this.startTime != null && !endTime.isAfter(this.startTime)) {
            throw new IllegalArgumentException("Auction end time must be after start time.");
        }
        this.endTime = endTime;
        markUpdated();
    }

    /**
     * Checks whether this auction is approved and active at the given reference date/time.
     */
    public boolean isActiveAt(LocalDateTime referenceTime) {
        LocalDateTime checkTime = referenceTime != null ? referenceTime : LocalDateTime.now();
        return status == ListingStatus.APPROVED
                && !checkTime.isBefore(startTime)
                && !checkTime.isAfter(endTime);
    }

    /**
     * Returns remaining time until endTime (Duration.ZERO if already ended).
     */
    public Duration getRemainingDuration(LocalDateTime referenceTime) {
        LocalDateTime checkTime = referenceTime != null ? referenceTime : LocalDateTime.now();
        if (!checkTime.isBefore(endTime)) {
            return Duration.ZERO;
        }
        return Duration.between(checkTime, endTime);
    }

    /**
     * Converts the auction start time to a timezone-aware ZonedDateTime.
     */
    public ZonedDateTime getStartTimeZoned(ZoneId zoneId) {
        ZoneId zone = zoneId != null ? zoneId : ZoneId.systemDefault();
        return startTime.atZone(zone);
    }

    /**
     * Converts the auction end time to a timezone-aware ZonedDateTime.
     */
    public ZonedDateTime getEndTimeZoned(ZoneId zoneId) {
        ZoneId zone = zoneId != null ? zoneId : ZoneId.systemDefault();
        return endTime.atZone(zone);
    }

    /**
     * Converts the auction end time to an exact UTC Instant using the given source zone.
     */
    public Instant getEndInstant(ZoneId sourceZone) {
        return getEndTimeZoned(sourceZone).toInstant();
    }

    public ListingStatus getStatus() {
        return status;
    }

    public void setStatus(ListingStatus status) {
        this.status = status;
        markUpdated();
    }

    public String getModerationNote() {
        return moderationNote;
    }

    public void setModerationNote(String moderationNote) {
        this.moderationNote = moderationNote;
        markUpdated();
    }

    public String getModeratedBy() {
        return moderatedBy;
    }

    public void setModeratedBy(String moderatedBy) {
        this.moderatedBy = moderatedBy != null ? moderatedBy : "Unmoderated";
        markUpdated();
    }

    public boolean isApproved() {
        return status == ListingStatus.APPROVED;
    }

    public boolean isPending() {
        return status == ListingStatus.PENDING;
    }

    public boolean isRejected() {
        return status == ListingStatus.REJECTED;
    }

    /**
     * Natural order by ID for TreeSet demonstrations.
     */
    @Override
    public int compareTo(Auction other) {
        if (other == null) {
            return 1;
        }
        return Integer.compare(this.getId(), other.getId());
    }

    @Override
    public String getSummary() {
        String sellerName = (seller != null) ? seller.getName() : "Unknown";
        return String.format("Auction #%d: '%s' | Seller: %s | Start: INR %.2f | Reserve: INR %.2f | Status: %s",
                getId(), productName, sellerName, startingPrice, reservePrice, status.getDisplayLabel());
    }

    @Override
    public String toString() {
        return getSummary();
    }
}
