package com.auction.model;

/**
 * Status of an auction listing during its lifecycle and moderation workflow.
 *
 * FR2 & FR3 moderation states:
 * - PENDING: Newly submitted by a seller, awaiting admin approval.
 * - APPROVED: Moderated and approved by an admin; active for bidding.
 * - REJECTED: Reviewed and rejected by an admin; cannot be bid upon.
 * - CLOSED: Auction has completed its bidding window.
 */
public enum ListingStatus {
    PENDING("Awaiting Admin Review"),
    APPROVED("Approved & Active"),
    REJECTED("Rejected by Admin"),
    CLOSED("Closed / Ended");

    private final String displayLabel;

    ListingStatus(String displayLabel) {
        this.displayLabel = displayLabel;
    }

    public String getDisplayLabel() {
        return displayLabel;
    }

    /**
     * Day 17 Switch Expression returning lifecycle guidance for each status.
     */
    public String getLifecycleGuidance() {
        return switch (this) {
            case PENDING -> "Awaiting administrator moderation before bidding opens.";
            case APPROVED -> "Live for bidding until auction deadline.";
            case REJECTED -> "Listing rejected by moderation; bidding disabled.";
            case CLOSED -> "Bidding window ended; proceed to FR7/FR8 fulfillment.";
        };
    }
}
