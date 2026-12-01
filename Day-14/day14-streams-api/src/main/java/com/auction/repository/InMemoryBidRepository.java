package com.auction.repository;

import com.auction.model.Bid;

import java.util.Comparator;
import java.util.List;

/**
 * Concrete implementation of BidRepository extending the generic InMemoryRepository<Bid, Integer>.
 *
 * Day 14 Streams API Refactoring:
 * - Uses stream filter/max pipelines for domain queries without mutable accumulator lists.
 */
public class InMemoryBidRepository extends InMemoryRepository<Bid, Integer> implements BidRepository {

    public InMemoryBidRepository() {
        super(Bid::getId);
    }

    @Override
    public synchronized List<Bid> findByAuctionId(int auctionId) {
        return findAll().stream()
                .filter(bid -> bid.getAuctionId() == auctionId)
                .toList();
    }

    @Override
    public synchronized List<Bid> findByBidderId(int bidderId) {
        return findAll().stream()
                .filter(bid -> bid.getBidderId() == bidderId)
                .toList();
    }

    @Override
    public synchronized Bid findHighestBid(int auctionId) {
        return findAll().stream()
                .filter(bid -> bid.getAuctionId() == auctionId)
                .max(Comparator.comparingDouble(Bid::getAmount))
                .orElse(null);
    }
}
