package com.auction.exception;

/**
 * Thrown when a requested bidder cannot be found by ID or username.
 */
public class BidderNotFoundException extends RuntimeException {

    public BidderNotFoundException(int bidderId) {
        super("Bidder not found with ID: " + bidderId);
    }

    public BidderNotFoundException(String message) {
        super(message);
    }
}
