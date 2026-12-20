package com.auctionhub.day29.product.dto;

import java.math.BigDecimal;

public record ProductResponse(
        Long id,
        Long categoryId,
        String name,
        String description,
        BigDecimal startingPrice,
        String category,
        String status
) {
}
