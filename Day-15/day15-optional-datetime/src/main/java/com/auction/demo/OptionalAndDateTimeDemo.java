package com.auction.demo;

import com.auction.exception.AuctionNotFoundException;
import com.auction.model.Auction;
import com.auction.model.Seller;
import com.auction.service.AuctionManager;
import com.auction.service.AuthService;
import com.auction.service.SubscriptionCalculator;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Demonstrates all required Optional class patterns and SubscriptionCalculator java.time operations.
 */
public class OptionalAndDateTimeDemo {

    public static void runAllDemos() {
        demonstrateOptionalPatterns();
        demonstrateSubscriptionCalculator();
    }

    public static void demonstrateOptionalPatterns() {
        System.out.println("\n--- A. Optional Class Patterns ---");

        // 1. Optional.of(): only when value is guaranteed non-null
        Seller guaranteedSeller = new Seller(501, "Tech Hub", "tech@auction.com");
        Optional<Seller> presentOpt = Optional.of(guaranteedSeller);
        System.out.println("   1. Optional.of() present? " + presentOpt.isPresent() + " -> " + presentOpt.get().getName());

        // 2. Optional.ofNullable(): when a value might be null
        String nullableNote = null;
        Optional<String> fromNull = Optional.ofNullable(nullableNote);
        Optional<String> fromNonNull = Optional.ofNullable("Verified Seller");
        System.out.println("   2. Optional.ofNullable(null) isEmpty? " + fromNull.isEmpty()
                + " | ofNullable('Verified Seller') isPresent? " + fromNonNull.isPresent());

        // 3. Optional.empty(): explicitly representing no result
        Optional<Auction> noAuction = Optional.empty();
        System.out.println("   3. Optional.empty() isEmpty? " + noAuction.isEmpty());

        // 4. map() and flatMap()
        AuctionManager auctionManager = new AuctionManager();
        Optional<String> productNameUpper = auctionManager.findById(1001)
                .map(Auction::getProductName)
                .map(String::toUpperCase);
        System.out.println("   4. map() on Auction #1001 product name: " + productNameUpper.orElse("N/A"));

        Optional<String> sellerStoreFlatMapped = auctionManager.findById(1001)
                .flatMap(auction -> Optional.ofNullable(auction.getSeller()))
                .map(Seller::getStoreName);
        System.out.println("      flatMap() to seller store name: " + sellerStoreFlatMapped.orElse("No Store"));

        // 5. orElse() vs orElseGet()
        // Notice: orElse() ALWAYS evaluates its fallback argument eagerly even when Optional is present!
        // orElseGet(Supplier) ONLY invokes the supplier lazily when Optional is empty.
        AtomicInteger eagerCalls = new AtomicInteger(0);
        AtomicInteger lazyCalls = new AtomicInteger(0);

        String val1 = fromNonNull.orElse(buildFallback("eager", eagerCalls));
        String val2 = fromNonNull.orElseGet(() -> buildFallback("lazy", lazyCalls));
        System.out.println("   5. orElse() vs orElseGet() on PRESENT Optional:");
        System.out.println("      Result1=" + val1 + " (eager fallback called " + eagerCalls.get() + " time)");
        System.out.println("      Result2=" + val2 + " (lazy supplier called " + lazyCalls.get() + " times)");

        // 6. orElseThrow() when missing record must fail explicitly
        try {
            auctionManager.findById(9999)
                    .orElseThrow(() -> new AuctionNotFoundException(9999));
        } catch (AuctionNotFoundException ex) {
            System.out.println("   6. orElseThrow() missing ID 9999 threw: " + ex.getMessage());
        }

        // Real AuthService Optional search
        AuthService authService = new AuthService();
        authService.findByUsername("krishna").ifPresentOrElse(
                user -> System.out.println("   7. AuthService lookup 'krishna' found: " + user.getSummary()),
                () -> System.out.println("   7. User not found.")
        );
    }

    private static String buildFallback(String mode, AtomicInteger counter) {
        counter.incrementAndGet();
        return "Default-" + mode;
    }

    public static void demonstrateSubscriptionCalculator() {
        System.out.println("\n--- B. SubscriptionCalculator & java.time Operations ---");
        SubscriptionCalculator calc = new SubscriptionCalculator();

        LocalDate today = LocalDate.now();
        LocalDate startDate = today.minusMonths(2);
        Period planDuration = Period.ofMonths(3);

        // 1. Subscription expiry
        LocalDate expiryDate = calc.calculateExpiryDate(startDate, planDuration);
        System.out.println("   1. Start Date: " + calc.formatDdMmmYyyy(startDate)
                + " | Plan: 3 Months | Expiry Date: " + calc.formatDdMmmYyyy(expiryDate));

        // 2. Days remaining across active, expiring today, and expired cases
        System.out.println("   2. Days Remaining Checks:");
        System.out.println("      a) Active:         " + calc.calculateDaysRemaining(today, today.plusDays(15)).message());
        System.out.println("      b) Expiring Today: " + calc.calculateDaysRemaining(today, today).message());
        System.out.println("      c) Expired:        " + calc.calculateDaysRemaining(today, today.minusDays(5)).message());

        // 3. Grace period
        SubscriptionCalculator.GracePeriodResult grace = calc.calculateGracePeriod(expiryDate, 7);
        System.out.println("   3. Original Expiry: " + calc.formatDdMmYyyy(grace.originalExpiryDate())
                + " | Grace Period: 7 days | Final Grace End Date: " + calc.formatDdMmYyyy(grace.gracePeriodEndDate()));

        // 4. Period vs Duration
        Period dateDiff = calc.calculatePeriodDifference(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 4, 16));
        var timeDiff = calc.calculateDurationDifference(
                LocalDateTime.of(2026, 12, 2, 10, 0, 0),
                LocalDateTime.of(2026, 12, 2, 14, 30, 0)
        );
        System.out.println("   4. Period (2026-01-01 to 2026-04-16): "
                + dateDiff.getMonths() + " months, " + dateDiff.getDays() + " days");
        System.out.println("      Duration (10:00 to 14:30): "
                + timeDiff.toHours() + " hours (" + timeDiff.toMinutes() + " minutes)");

        // 5. DateTimeFormatter formats
        System.out.println("   5. DateTimeFormatter Examples:");
        System.out.println("      dd-MM-yyyy:          " + calc.formatDdMmYyyy(expiryDate));
        System.out.println("      dd MMM yyyy:         " + calc.formatDdMmmYyyy(expiryDate));
        System.out.println("      yyyy-MM-dd HH:mm:ss: " + calc.formatDateTime(LocalDateTime.of(2026, 12, 2, 14, 30, 0)));

        // 6. IST and UTC conversion
        Instant sampleInstant = Instant.parse("2026-12-02T09:00:00Z");
        SubscriptionCalculator.IstUtcConversionResult conv = calc.representInstantInIstAndUtc(sampleInstant);
        System.out.println("   6. IST / UTC Conversion for Instant " + conv.instant() + ":");
        System.out.println("      UTC: " + conv.formattedUtc());
        System.out.println("      IST: " + conv.formattedIst());
        System.out.println("      (Same exact instant in time; IST local clock is +05:30 ahead of UTC.)");
    }
}
