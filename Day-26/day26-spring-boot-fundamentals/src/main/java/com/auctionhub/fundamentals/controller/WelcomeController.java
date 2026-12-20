package com.auctionhub.fundamentals.controller;

import com.auctionhub.fundamentals.dto.AuctionSettingsResponse;
import com.auctionhub.fundamentals.dto.AuctionSummaryDto;
import com.auctionhub.fundamentals.dto.WelcomeResponse;
import com.auctionhub.fundamentals.service.AuctionPlatformService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST Controller exposing welcome, externalized configuration, and sample auction endpoints.
 * Keeps all logic inside AuctionPlatformService.
 */
@RestController
@RequestMapping("/api/v1")
public class WelcomeController {

    private final AuctionPlatformService platformService;

    public WelcomeController(AuctionPlatformService platformService) {
        this.platformService = platformService;
    }

    @GetMapping("/welcome")
    public ResponseEntity<WelcomeResponse> welcome() {
        return ResponseEntity.ok(platformService.getWelcomeDetails());
    }

    @GetMapping("/config")
    public ResponseEntity<AuctionSettingsResponse> config() {
        return ResponseEntity.ok(platformService.getSettings());
    }

    @GetMapping("/auctions")
    public ResponseEntity<List<AuctionSummaryDto>> featuredAuctions() {
        return ResponseEntity.ok(platformService.getFeaturedAuctions());
    }
}
