package com.auctionhub.day29;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point for Day 29 RESTful API Development (Part 2).
 * Demonstrates JSON/XML content negotiation, PATCH partial updates,
 * nested resources (/authors/{id}/books, /categories/{id}/products), and URI versioning.
 */
@SpringBootApplication
public class Day29RestApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(Day29RestApiApplication.class, args);
    }
}
