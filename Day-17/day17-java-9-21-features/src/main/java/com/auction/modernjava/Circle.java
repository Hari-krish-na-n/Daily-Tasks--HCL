package com.auction.modernjava;

/**
 * Immutable Circle record implementing sealed Shape.
 * Records are implicitly final and generate constructor, radius(), equals(), hashCode(), and toString().
 */
public record Circle(double radius) implements Shape {

    /**
     * Compact constructor validating positive radius before field assignment.
     */
    public Circle {
        if (radius <= 0) {
            throw new IllegalArgumentException("Circle radius must be positive. Given: " + radius);
        }
    }
}
