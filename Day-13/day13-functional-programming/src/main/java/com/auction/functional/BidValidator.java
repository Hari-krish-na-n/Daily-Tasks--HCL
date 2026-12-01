package com.auction.functional;

import com.auction.model.Bidder;

/**
 * Custom functional interface for validating auction bids via lambda expressions.
 *
 * Why exactly ONE abstract method?
 * A lambda expression is an anonymous implementation of an interface's single abstract method (SAM).
 * If an interface had two or more abstract methods, the Java compiler could not tell which method
 * the lambda body is implementing.
 *
 * Default and static methods ARE allowed in a @FunctionalInterface because they already provide
 * concrete implementations and do not introduce ambiguity for lambda target typing.
 */
@FunctionalInterface
public interface BidValidator {

    /**
     * Single abstract method (SAM) evaluating whether a proposed bid is valid.
     *
     * @param currentBid the current highest bid on the auction
     * @param newBid     the candidate bid amount
     * @param bidder     the bidder placing the bid (may be null for anonymous/basic rules)
     * @return true if valid, false otherwise
     */
    boolean validate(double currentBid, double newBid, Bidder bidder);

    /**
     * Default method: composes this validator with another validator using logical AND.
     */
    default BidValidator and(BidValidator other) {
        if (other == null) {
            return this;
        }
        return (currentBid, newBid, bidder) ->
                this.validate(currentBid, newBid, bidder) && other.validate(currentBid, newBid, bidder);
    }

    /**
     * Static helper: returns a reusable BidValidator checking minimum bid increment.
     */
    static BidValidator minimumIncrement(double minIncrement) {
        return (currentBid, newBid, bidder) -> newBid >= currentBid + minIncrement;
    }
}
