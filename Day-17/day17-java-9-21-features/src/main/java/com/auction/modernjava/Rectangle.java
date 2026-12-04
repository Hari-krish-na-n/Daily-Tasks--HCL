package com.auction.modernjava;

/**
 * Immutable Rectangle record implementing sealed Shape.
 */
public record Rectangle(double width, double height) implements Shape {

    public Rectangle {
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("Rectangle width and height must be positive.");
        }
    }
}
