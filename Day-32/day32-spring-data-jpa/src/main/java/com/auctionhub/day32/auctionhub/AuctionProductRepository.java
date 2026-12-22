package com.auctionhub.day32.auctionhub;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AuctionProductRepository extends JpaRepository<AuctionProduct, Long> {
    List<AuctionProduct> findByCategoryIgnoreCase(String category);
    List<AuctionProduct> findByStatusIgnoreCase(String status);
}
