package com.auctionhub.day30.books.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/**
 * Validates ISBN-10 and ISBN-13 strings using their official check-digit algorithms.
 * Hyphens and spaces are stripped before checksum calculation.
 * Null or blank values are treated as valid so @NotBlank controls requiredness.
 */
public class IsbnValidator implements ConstraintValidator<ValidIsbn, String> {

    @Override
    public void initialize(ValidIsbn constraintAnnotation) {
        // No annotation attributes to cache
    }

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null || value.isBlank()) {
            return true;
        }
        String normalized = value.replaceAll("[\\s-]", "");
        if (normalized.length() == 10) {
            return isValidIsbn10(normalized);
        }
        if (normalized.length() == 13) {
            return isValidIsbn13(normalized);
        }
        return false;
    }

    private boolean isValidIsbn10(String isbn) {
        int sum = 0;
        for (int i = 0; i < 9; i++) {
            char c = isbn.charAt(i);
            if (!Character.isDigit(c)) {
                return false;
            }
            sum += (c - '0') * (10 - i);
        }
        char last = Character.toUpperCase(isbn.charAt(9));
        int checkValue;
        if (last == 'X') {
            checkValue = 10;
        } else if (Character.isDigit(last)) {
            checkValue = last - '0';
        } else {
            return false;
        }
        sum += checkValue;
        return sum % 11 == 0;
    }

    private boolean isValidIsbn13(String isbn) {
        int sum = 0;
        for (int i = 0; i < 13; i++) {
            char c = isbn.charAt(i);
            if (!Character.isDigit(c)) {
                return false;
            }
            int digit = c - '0';
            sum += (i % 2 == 0) ? digit : digit * 3;
        }
        return sum % 10 == 0;
    }
}
