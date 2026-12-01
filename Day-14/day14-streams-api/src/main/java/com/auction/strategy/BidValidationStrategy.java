package com.auction.strategy;

import com.auction.model.AuctionItem;
import com.auction.model.Bidder;

/**
 * BidValidationStrategy is the Strategy interface for bid validation.
 *
 * Annotated with @FunctionalInterface in Day 13 so callers can supply lightweight
 * lambda validation strategies directly while existing concrete OOP classes
 * (StandardBidValidationStrategy, PremiumBidValidationStrategy) remain unchanged.
 */
@FunctionalInterface
public interface BidValidationStrategy {

    /**
     * Validates whether the given bid amount is acceptable for the auction.
     *
     * @param item      the auction item being bid on
     * @param bidder    the bidder placing the bid
     * @param bidAmount the amount the bidder wants to bid
     * @return true if the bid should be accepted, false otherwise
     */
    boolean isValidBid(AuctionItem item, Bidder bidder, double bidAmount);

    /**
     * Returns a short description of this strategy, useful for logging.
     * Default implementation allows lambda-based strategies without extra boilerplate.
     */
    default String getStrategyName() {
        return "LambdaBidValidation";
    }
}
