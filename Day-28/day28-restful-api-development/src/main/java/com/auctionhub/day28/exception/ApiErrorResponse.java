package com.auctionhub.day28.exception;

import java.time.Instant;
import java.util.Map;

/**
 * Standard JSON error payload returned by GlobalExceptionHandler.
 */
public record ApiErrorResponse(
        int status,
        String error,
        String message,
        String path,
        Instant timestamp,
        Map<String, String> fieldErrors
) {
}
