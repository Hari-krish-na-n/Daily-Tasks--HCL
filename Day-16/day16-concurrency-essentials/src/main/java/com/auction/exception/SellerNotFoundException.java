package com.auction.exception;

/**
 * Thrown when a requested seller cannot be found by ID or username.
 */
public class SellerNotFoundException extends RuntimeException {

    public SellerNotFoundException(int sellerId) {
        super("Seller not found with ID: " + sellerId);
    }

    public SellerNotFoundException(String message) {
        super(message);
    }
}
