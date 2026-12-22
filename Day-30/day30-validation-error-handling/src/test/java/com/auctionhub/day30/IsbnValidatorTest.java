package com.auctionhub.day30;

import com.auctionhub.day30.books.validation.IsbnValidator;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class IsbnValidatorTest {

    private final IsbnValidator validator = new IsbnValidator();

    @Test
    void acceptsValidIsbn13AndIsbn10() {
        assertTrue(validator.isValid("9780134685991", null));
        assertTrue(validator.isValid("978-0-13-468599-1", null));
        assertTrue(validator.isValid("0-306-40615-2", null));
        assertTrue(validator.isValid("0306406152", null));
        assertTrue(validator.isValid("043942089X", null));
    }

    @Test
    void rejectsInvalidChecksumsAndFormats() {
        assertFalse(validator.isValid("9780134685992", null)); // bad ISBN-13 checksum
        assertFalse(validator.isValid("0306406153", null));    // bad ISBN-10 checksum
        assertFalse(validator.isValid("12345", null));         // wrong length
        assertFalse(validator.isValid("978013468599A", null)); // non-digit in ISBN-13
    }
}
