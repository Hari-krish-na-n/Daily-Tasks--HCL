package com.auction.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.time.ZoneId;
import java.time.ZonedDateTime;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Day 15 - SubscriptionCalculator java.time Tests")
public class SubscriptionCalculatorTest {

    private static final LocalDate FIXED_TODAY = LocalDate.of(2026, 12, 2);
    private SubscriptionCalculator calculator;

    @BeforeEach
    void setUp() {
        ZoneId ist = ZoneId.of("Asia/Kolkata");
        Instant fixedInstant = FIXED_TODAY.atStartOfDay(ist).toInstant();
        Clock fixedClock = Clock.fixed(fixedInstant, ist);
        calculator = new SubscriptionCalculator(fixedClock);
    }

    @Test
    @DisplayName("Calculates expiry date from start date and Period duration")
    void testCalculateExpiryDate() {
        LocalDate start = LocalDate.of(2026, 1, 15);
        assertEquals(LocalDate.of(2026, 4, 15), calculator.calculateExpiryDate(start, Period.ofMonths(3)));
        assertEquals(LocalDate.of(2027, 1, 15), calculator.calculateExpiryDate(start, 12));
        assertThrows(IllegalArgumentException.class, () -> calculator.calculateExpiryDate(start, Period.ZERO));
    }

    @Test
    @DisplayName("Calculates days remaining for active, expiring today, and expired subscriptions")
    void testDaysRemainingAllStates() {
        // Active (10 days remaining)
        var active = calculator.calculateDaysRemaining(FIXED_TODAY.plusDays(10));
        assertEquals(SubscriptionCalculator.SubscriptionStatus.ACTIVE, active.status());
        assertEquals(10L, active.daysRemaining());

        // Expiring today (0 days remaining)
        var expiringToday = calculator.calculateDaysRemaining(FIXED_TODAY);
        assertEquals(SubscriptionCalculator.SubscriptionStatus.EXPIRING_TODAY, expiringToday.status());
        assertEquals(0L, expiringToday.daysRemaining());

        // Expired (5 days ago -> -5)
        var expired = calculator.calculateDaysRemaining(FIXED_TODAY.minusDays(5));
        assertEquals(SubscriptionCalculator.SubscriptionStatus.EXPIRED, expired.status());
        assertEquals(-5L, expired.daysRemaining());
    }

    @Test
    @DisplayName("Grace period preserves original expiry date and computes final grace end date")
    void testGracePeriodCalculation() {
        LocalDate originalExpiry = LocalDate.of(2026, 12, 31);
        var grace = calculator.calculateGracePeriod(originalExpiry, 7);

        assertEquals(LocalDate.of(2026, 12, 31), grace.originalExpiryDate());
        assertEquals(LocalDate.of(2027, 1, 7), grace.gracePeriodEndDate());
        assertNotEquals(grace.originalExpiryDate(), grace.gracePeriodEndDate());
    }

    @Test
    @DisplayName("Calculates Period (date-based) and Duration (time-based) differences accurately")
    void testPeriodAndDurationCalculations() {
        Period period = calculator.calculatePeriodDifference(
                LocalDate.of(2026, 1, 1), LocalDate.of(2026, 3, 16));
        assertEquals(0, period.getYears());
        assertEquals(2, period.getMonths());
        assertEquals(15, period.getDays());

        Duration duration = calculator.calculateDurationDifference(
                LocalDateTime.of(2026, 12, 2, 9, 0, 0),
                LocalDateTime.of(2026, 12, 2, 11, 45, 30));
        assertEquals(2L, duration.toHours());
        assertEquals(165L, duration.toMinutes());
        assertEquals(9930L, duration.getSeconds());
    }

    @Test
    @DisplayName("DateTimeFormatter formats dates and date-times into expected patterns")
    void testDateFormatting() {
        LocalDate date = LocalDate.of(2026, 12, 2);
        LocalDateTime dateTime = LocalDateTime.of(2026, 12, 2, 14, 5, 9);

        assertEquals("02-12-2026", calculator.formatDdMmYyyy(date));
        assertEquals("02 Dec 2026", calculator.formatDdMmmYyyy(date));
        assertEquals("2026-12-02 14:05:09", calculator.formatDateTime(dateTime));
    }

    @Test
    @DisplayName("IST and UTC conversion preserves exact Instant while adjusting local time by +05:30")
    void testIstAndUtcConversion() {
        Instant instant = Instant.parse("2026-12-02T09:00:00Z");
        var res = calculator.representInstantInIstAndUtc(instant);

        assertEquals(instant, res.istDateTime().toInstant());
        assertEquals(instant, res.utcDateTime().toInstant());
        assertEquals(9, res.utcDateTime().getHour());
        assertEquals(14, res.istDateTime().getHour());
        assertEquals(30, res.istDateTime().getMinute());

        // Round-trip conversion IST -> UTC -> IST
        LocalDateTime istWallClock = LocalDateTime.of(2026, 12, 2, 14, 30, 0);
        ZonedDateTime convertedUtc = calculator.convertIstToUtc(istWallClock);
        assertEquals(9, convertedUtc.getHour());
        assertEquals(0, convertedUtc.getMinute());

        ZonedDateTime backToIst = calculator.convertUtcToIst(convertedUtc.toLocalDateTime());
        assertEquals(istWallClock, backToIst.toLocalDateTime());
    }
}
