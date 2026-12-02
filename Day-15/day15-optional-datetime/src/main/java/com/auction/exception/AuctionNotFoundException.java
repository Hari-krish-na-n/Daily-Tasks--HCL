package com.auction.exception;

/**
 * Thrown when a requested auction or auction item cannot be found by ID.
 */
public class AuctionNotFoundException extends RuntimeException {

    public AuctionNotFoundException(int auctionId) {
        super("Auction not found with ID: " + auctionId);
    }

    public AuctionNotFoundException(String message) {
        super(message);
    }
}
