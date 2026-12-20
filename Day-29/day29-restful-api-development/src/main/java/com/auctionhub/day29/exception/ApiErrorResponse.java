package com.auctionhub.day29.exception;

import java.time.Instant;
import java.util.Map;

/**
 * Standard error payload serialized as JSON or XML according to client Accept negotiation.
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
