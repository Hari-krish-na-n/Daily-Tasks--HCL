package com.auctionhub.day29.exception;

/**
 * Thrown when a requested Author, Book, Category, Product, or nested relationship is not found.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
