package com.auctionhub.day30.auctionhub.controller;

import com.auctionhub.day30.auctionhub.dto.AuctionScheduleRequest;
import com.auctionhub.day30.auctionhub.dto.BidPlacementRequest;
import com.auctionhub.day30.auctionhub.dto.BuyerRegistrationRequest;
import com.auctionhub.day30.auctionhub.dto.PaymentRequest;
import com.auctionhub.day30.auctionhub.dto.ProductSubmissionRequest;
import com.auctionhub.day30.auctionhub.dto.SellerRegistrationRequest;
import com.auctionhub.day30.auctionhub.service.AuctionHubService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/auctionhub")
public class AuctionHubController {

    private final AuctionHubService auctionHubService;

    public AuctionHubController(AuctionHubService auctionHubService) {
        this.auctionHubService = auctionHubService;
    }

    @PostMapping("/sellers")
    public ResponseEntity<Map<String, Object>> registerSeller(@Valid @RequestBody SellerRegistrationRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(auctionHubService.registerSeller(request));
    }

    @PostMapping("/buyers")
    public ResponseEntity<Map<String, Object>> registerBuyer(@Valid @RequestBody BuyerRegistrationRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(auctionHubService.registerBuyer(request));
    }

    @PostMapping("/products")
    public ResponseEntity<Map<String, Object>> submitProduct(@Valid @RequestBody ProductSubmissionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(auctionHubService.submitProduct(request));
    }

    @PostMapping("/auctions/schedule")
    public ResponseEntity<Map<String, Object>> scheduleAuction(@Valid @RequestBody AuctionScheduleRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(auctionHubService.scheduleAuction(request));
    }

    @PostMapping("/bids")
    public ResponseEntity<Map<String, Object>> placeBid(@Valid @RequestBody BidPlacementRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(auctionHubService.placeBid(request));
    }

    @PostMapping("/payments")
    public ResponseEntity<Map<String, Object>> processPayment(@Valid @RequestBody PaymentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(auctionHubService.processPayment(request));
    }
}
