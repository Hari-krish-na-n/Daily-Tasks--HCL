package com.auction.repository;

import com.auction.model.Bid;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * Concrete implementation of BidRepository extending the generic InMemoryRepository<Bid, Integer>.
 *
 * Day 14/15 Refactoring:
 * - Uses stream filter/max pipelines for domain queries.
 * - Returns Optional<Bid> from findHighestBid() instead of returning null.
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
    public synchronized Optional<Bid> findHighestBid(int auctionId) {
        return findAll().stream()
                .filter(bid -> bid.getAuctionId() == auctionId)
                .max(Comparator.comparingDouble(Bid::getAmount));
    }
}
