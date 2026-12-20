package com.auctionhub.day28.exception;

/**
 * Thrown when a requested Book or Product does not exist in in-memory storage.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
