package com.auctionhub.day30.auctionhub.service;

import com.auctionhub.day30.auctionhub.dto.AuctionScheduleRequest;
import com.auctionhub.day30.auctionhub.dto.BidPlacementRequest;
import com.auctionhub.day30.auctionhub.dto.BuyerRegistrationRequest;
import com.auctionhub.day30.auctionhub.dto.PaymentRequest;
import com.auctionhub.day30.auctionhub.dto.ProductSubmissionRequest;
import com.auctionhub.day30.auctionhub.dto.SellerRegistrationRequest;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class AuctionHubService {

    private final AtomicLong idGenerator = new AtomicLong(1000);

    public Map<String, Object> registerSeller(SellerRegistrationRequest request) {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("sellerId", idGenerator.incrementAndGet());
        response.put("username", request.username().trim());
        response.put("storeName", request.storeName().trim());
        response.put("status", "REGISTERED");
        return response;
    }

    public Map<String, Object> registerBuyer(BuyerRegistrationRequest request) {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("buyerId", idGenerator.incrementAndGet());
        response.put("username", request.username().trim());
        response.put("maxBudget", request.maxBudget());
        response.put("status", "REGISTERED");
        return response;
    }

    public Map<String, Object> submitProduct(ProductSubmissionRequest request) {
        if (request.reservePrice().compareTo(request.startingPrice()) < 0) {
            throw new IllegalArgumentException("Reserve price must not be below starting price");
        }
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("productId", idGenerator.incrementAndGet());
        response.put("productName", request.productName().trim());
        response.put("startingPrice", request.startingPrice());
        response.put("reservePrice", request.reservePrice());
        response.put("status", "PENDING_APPROVAL");
        return response;
    }

    public Map<String, Object> scheduleAuction(AuctionScheduleRequest request) {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("auctionId", idGenerator.incrementAndGet());
        response.put("productId", request.productId());
        response.put("startTime", request.startTime());
        response.put("endTime", request.endTime());
        response.put("status", "SCHEDULED");
        return response;
    }

    public Map<String, Object> placeBid(BidPlacementRequest request) {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("bidId", idGenerator.incrementAndGet());
        response.put("auctionId", request.auctionId());
        response.put("bidderId", request.bidderId());
        response.put("amount", request.amount());
        response.put("status", "ACCEPTED");
        return response;
    }

    public Map<String, Object> processPayment(PaymentRequest request) {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("paymentId", idGenerator.incrementAndGet());
        response.put("auctionId", request.auctionId());
        response.put("buyerId", request.buyerId());
        response.put("amount", request.amount());
        response.put("paymentMethod", request.paymentMethod());
        response.put("status", "PAID");
        return response;
    }
}
