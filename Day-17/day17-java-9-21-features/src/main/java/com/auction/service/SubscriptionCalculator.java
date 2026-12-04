package com.auction.service;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

/**
 * Day 15: Subscription Calculator powered by the modern java.time API.
 *
 * Uses an injectable Clock so production code uses the real system clock while
 * unit tests can inject Clock.fixed(...) for 100% deterministic results.
 */
public class SubscriptionCalculator {

    public static final ZoneId IST_ZONE = ZoneId.of("Asia/Kolkata");
    public static final ZoneId UTC_ZONE = ZoneId.of("UTC");

    public static final DateTimeFormatter FORMAT_DD_MM_YYYY = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    public static final DateTimeFormatter FORMAT_DD_MMM_YYYY = DateTimeFormatter.ofPattern("dd MMM yyyy");
    public static final DateTimeFormatter FORMAT_YYYY_MM_DD_HH_MM_SS =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    public static final DateTimeFormatter FORMAT_ZONED =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss z (XXX)");

    public enum SubscriptionStatus {
        ACTIVE,
        EXPIRING_TODAY,
        EXPIRED
    }

    public record DaysRemainingResult(
            LocalDate currentDate,
            LocalDate expiryDate,
            long daysRemaining,
            SubscriptionStatus status,
            String message
    ) {}

    public record GracePeriodResult(
            LocalDate originalExpiryDate,
            Period gracePeriod,
            LocalDate gracePeriodEndDate
    ) {}

    public record IstUtcConversionResult(
            Instant instant,
            ZonedDateTime istDateTime,
            ZonedDateTime utcDateTime,
            String formattedIst,
            String formattedUtc
    ) {}

    private final Clock clock;

    public SubscriptionCalculator() {
        this(Clock.systemDefaultZone());
    }

    public SubscriptionCalculator(Clock clock) {
        this.clock = Objects.requireNonNull(clock, "Clock cannot be null");
    }

    /**
     * 1. Calculates subscription expiry date from a start date and a Period duration.
     */
    public LocalDate calculateExpiryDate(LocalDate startDate, Period duration) {
        Objects.requireNonNull(startDate, "Start date cannot be null");
        Objects.requireNonNull(duration, "Subscription duration cannot be null");
        if (duration.isNegative() || duration.isZero()) {
            throw new IllegalArgumentException("Subscription duration must be positive.");
        }
        return startDate.plus(duration);
    }

    /**
     * Convenience overload accepting duration in months.
     */
    public LocalDate calculateExpiryDate(LocalDate startDate, int durationMonths) {
        if (durationMonths <= 0) {
            throw new IllegalArgumentException("Duration months must be positive.");
        }
        return calculateExpiryDate(startDate, Period.ofMonths(durationMonths));
    }

    /**
     * 2. Calculates days remaining from the configured Clock's current date until expiryDate.
     * Handles ACTIVE, EXPIRING_TODAY, and EXPIRED subscriptions.
     */
    public DaysRemainingResult calculateDaysRemaining(LocalDate expiryDate) {
        return calculateDaysRemaining(LocalDate.now(clock), expiryDate);
    }

    public DaysRemainingResult calculateDaysRemaining(LocalDate currentDate, LocalDate expiryDate) {
        Objects.requireNonNull(currentDate, "Current date cannot be null");
        Objects.requireNonNull(expiryDate, "Expiry date cannot be null");

        long days = ChronoUnit.DAYS.between(currentDate, expiryDate);
        SubscriptionStatus status;
        String message;

        if (days > 0) {
            status = SubscriptionStatus.ACTIVE;
            message = "Subscription is ACTIVE (" + days + " day(s) remaining).";
        } else if (days == 0) {
            status = SubscriptionStatus.EXPIRING_TODAY;
            message = "Subscription EXPIRES TODAY (" + formatDdMmmYyyy(expiryDate) + ").";
        } else {
            status = SubscriptionStatus.EXPIRED;
            message = "Subscription EXPIRED " + Math.abs(days) + " day(s) ago.";
        }

        return new DaysRemainingResult(currentDate, expiryDate, days, status, message);
    }

    /**
     * 3. Calculates the final grace-period eligibility date while preserving the original expiry date.
     */
    public GracePeriodResult calculateGracePeriod(LocalDate originalExpiryDate, Period gracePeriod) {
        Objects.requireNonNull(originalExpiryDate, "Original expiry date cannot be null");
        Objects.requireNonNull(gracePeriod, "Grace period cannot be null");
        if (gracePeriod.isNegative()) {
            throw new IllegalArgumentException("Grace period cannot be negative.");
        }
        LocalDate graceEndDate = originalExpiryDate.plus(gracePeriod);
        return new GracePeriodResult(originalExpiryDate, gracePeriod, graceEndDate);
    }

    public GracePeriodResult calculateGracePeriod(LocalDate originalExpiryDate, int graceDays) {
        if (graceDays < 0) {
            throw new IllegalArgumentException("Grace days cannot be negative.");
        }
        return calculateGracePeriod(originalExpiryDate, Period.ofDays(graceDays));
    }

    /**
     * 4a. Calculates a date-based difference using Period (years, months, days).
     */
    public Period calculatePeriodDifference(LocalDate startDate, LocalDate endDate) {
        Objects.requireNonNull(startDate, "Start date cannot be null");
        Objects.requireNonNull(endDate, "End date cannot be null");
        return Period.between(startDate, endDate);
    }

    /**
     * 4b. Calculates a time-based difference using Duration (hours, minutes, seconds, nanos).
     */
    public Duration calculateDurationDifference(LocalDateTime startDateTime, LocalDateTime endDateTime) {
        Objects.requireNonNull(startDateTime, "Start date-time cannot be null");
        Objects.requireNonNull(endDateTime, "End date-time cannot be null");
        return Duration.between(startDateTime, endDateTime);
    }

    public Duration calculateDurationDifference(Instant startInstant, Instant endInstant) {
        Objects.requireNonNull(startInstant, "Start instant cannot be null");
        Objects.requireNonNull(endInstant, "End instant cannot be null");
        return Duration.between(startInstant, endInstant);
    }

    /**
     * 5. Date and DateTime formatting helpers using DateTimeFormatter.
     */
    public String formatDdMmYyyy(LocalDate date) {
        Objects.requireNonNull(date, "Date cannot be null");
        return date.format(FORMAT_DD_MM_YYYY);
    }

    public String formatDdMmmYyyy(LocalDate date) {
        Objects.requireNonNull(date, "Date cannot be null");
        return date.format(FORMAT_DD_MMM_YYYY);
    }

    public String formatDateTime(LocalDateTime dateTime) {
        Objects.requireNonNull(dateTime, "DateTime cannot be null");
        return dateTime.format(FORMAT_YYYY_MM_DD_HH_MM_SS);
    }

    /**
     * 6. Converts an exact Instant into both Asia/Kolkata (IST) and UTC ZonedDateTime representations.
     * Both ZonedDateTime objects represent the exact same instant in time, differing by +05:30 in wall-clock display.
     */
    public IstUtcConversionResult representInstantInIstAndUtc(Instant instant) {
        Objects.requireNonNull(instant, "Instant cannot be null");
        ZonedDateTime ist = instant.atZone(IST_ZONE);
        ZonedDateTime utc = instant.atZone(UTC_ZONE);
        return new IstUtcConversionResult(
                instant,
                ist,
                utc,
                ist.format(FORMAT_ZONED),
                utc.format(FORMAT_ZONED)
        );
    }

    /**
     * Converts a local wall-clock date/time in Asia/Kolkata (IST) to the equivalent UTC ZonedDateTime.
     */
    public ZonedDateTime convertIstToUtc(LocalDateTime istLocalDateTime) {
        Objects.requireNonNull(istLocalDateTime, "LocalDateTime cannot be null");
        return istLocalDateTime.atZone(IST_ZONE).withZoneSameInstant(UTC_ZONE);
    }

    /**
     * Converts a local wall-clock date/time in UTC to the equivalent Asia/Kolkata (IST) ZonedDateTime.
     */
    public ZonedDateTime convertUtcToIst(LocalDateTime utcLocalDateTime) {
        Objects.requireNonNull(utcLocalDateTime, "LocalDateTime cannot be null");
        return utcLocalDateTime.atZone(UTC_ZONE).withZoneSameInstant(IST_ZONE);
    }
}
