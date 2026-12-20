package com.auctionhub.day28;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point for Day 28 RESTful API Development (Part 1).
 * Uses in-memory collections (no JPA or database) for Books API and AuctionHub Product API.
 */
@SpringBootApplication
public class Day28RestApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(Day28RestApiApplication.class, args);
    }
}
