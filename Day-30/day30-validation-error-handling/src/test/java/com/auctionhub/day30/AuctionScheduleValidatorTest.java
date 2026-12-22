package com.auctionhub.day30;

import com.auctionhub.day30.auctionhub.dto.AuctionScheduleRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AuctionScheduleValidatorTest {

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void acceptsScheduleAtLeastSevenDaysInAdvanceWithValidWindow() {
        LocalDateTime start = LocalDateTime.now().plusDays(8);
        LocalDateTime end = start.plusHours(48);
        AuctionScheduleRequest request = new AuctionScheduleRequest(1001L, start, end);

        Set<ConstraintViolation<AuctionScheduleRequest>> violations = validator.validate(request);
        assertTrue(violations.isEmpty());
    }

    @Test
    void rejectsScheduleLessThanSevenDaysInAdvance() {
        LocalDateTime start = LocalDateTime.now().plusDays(2);
        LocalDateTime end = start.plusHours(24);
        AuctionScheduleRequest request = new AuctionScheduleRequest(1001L, start, end);

        Set<ConstraintViolation<AuctionScheduleRequest>> violations = validator.validate(request);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getMessage().contains("7 days in advance")));
    }

    @Test
    void rejectsEndTimeBeforeStartTime() {
        LocalDateTime start = LocalDateTime.now().plusDays(8);
        LocalDateTime end = start.minusHours(2);
        AuctionScheduleRequest request = new AuctionScheduleRequest(1001L, start, end);

        Set<ConstraintViolation<AuctionScheduleRequest>> violations = validator.validate(request);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getMessage().contains("after start time")));
    }
}
