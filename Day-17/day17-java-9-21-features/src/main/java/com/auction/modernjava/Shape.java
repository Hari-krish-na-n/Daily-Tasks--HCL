package com.auction.modernjava;

/**
 * Sealed interface restricting which shapes can implement Shape.
 *
 * Modifiers in a sealed hierarchy:
 * - sealed     : allows extension/implementation ONLY by classes/records listed in 'permits'.
 * - final      : cannot be extended further (all Java records are implicitly final).
 * - non-sealed : opens a permitted subclass back up for unrestricted inheritance.
 */
public sealed interface Shape permits Circle, Rectangle, Triangle {
}
