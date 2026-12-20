package com.auctionhub.fundamentals;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

/**
 * Entry point for Day 26 AuctionHub Spring Boot Fundamentals application.
 *
 * @SpringBootApplication combines:
 * 1. @SpringBootConfiguration (Java config root)
 * 2. @EnableAutoConfiguration (triggers spring-boot-autoconfigure conditional beans)
 * 3. @ComponentScan (scans com.auctionhub.fundamentals.* packages)
 */
@SpringBootApplication
@ConfigurationPropertiesScan
public class AuctionHubServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(AuctionHubServiceApplication.class, args);
    }
}
