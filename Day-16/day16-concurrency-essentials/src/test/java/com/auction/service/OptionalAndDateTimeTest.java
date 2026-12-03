package com.auction.service;

import com.auction.exception.AuctionNotFoundException;
import com.auction.exception.BidderNotFoundException;
import com.auction.exception.SellerNotFoundException;
import com.auction.model.Auction;
import com.auction.model.AuctionItem;
import com.auction.model.BidResult;
import com.auction.model.Bidder;
import com.auction.model.ListingStatus;
import com.auction.model.Seller;
import com.auction.model.User;
import com.auction.strategy.StandardBidValidationStrategy;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Day 15 - Optional Lookup & Auction Date/Time Tests")
public class OptionalAndDateTimeTest {

    // =========================================================================
    // OPTIONAL TESTS
    // =========================================================================

    @Test
    @DisplayName("Existing ID returns present Optional and missing ID returns empty Optional")
    void testPresentAndEmptyOptionals() {
        AuctionManager manager = new AuctionManager();
        Optional<Auction> found = manager.findById(1001);
        assertTrue(found.isPresent());
        assertEquals("MacBook Pro M3", found.orElseThrow().getProductName());

        Optional<Auction> missing = manager.findById(9999);
        assertTrue(missing.isEmpty());

        AuthService auth = new AuthService();
        assertTrue(auth.findById(103).isPresent());
        assertTrue(auth.findById(999).isEmpty());
        assertTrue(auth.login("krishna", "krishna123").isPresent());
        assertTrue(auth.login("krishna", "wrong").isEmpty());
    }

    @Test
    @DisplayName("orElse() evaluates fallback eagerly while orElseGet() evaluates supplier lazily")
    void testOrElseVsOrElseGetLaziness() {
        Optional<String> present = Optional.of("ActiveAuction");
        AtomicBoolean eagerCalled = new AtomicBoolean(false);
        AtomicBoolean lazyCalled = new AtomicBoolean(false);

        String r1 = present.orElse(markAndReturn("Fallback", eagerCalled));
        String r2 = present.orElseGet(() -> markAndReturn("Fallback", lazyCalled));

        assertEquals("ActiveAuction", r1);
        assertEquals("ActiveAuction", r2);
        assertTrue(eagerCalled.get(), "orElse() always evaluates its argument");
        assertFalse(lazyCalled.get(), "orElseGet() must not invoke Supplier when Optional is present");

        Optional<String> empty = Optional.empty();
        assertEquals("Fallback", empty.orElse("Fallback"));
        assertEquals("Fallback", empty.orElseGet(() -> markAndReturn("Fallback", lazyCalled)));
        assertTrue(lazyCalled.get(), "orElseGet() invokes Supplier when Optional is empty");
    }

    private String markAndReturn(String value, AtomicBoolean flag) {
        flag.set(true);
        return value;
    }

    @Test
    @DisplayName("orElseThrow() throws AuctionNotFoundException, BidderNotFoundException, SellerNotFoundException")
    void testOrElseThrowCustomExceptions() {
        AuctionManager manager = new AuctionManager();
        assertThrows(AuctionNotFoundException.class,
                () -> manager.moderateListing(9999, "admin", true, "note"));

        AuthService auth = new AuthService();
        assertThrows(BidderNotFoundException.class, () -> auth.getBidderOrThrow(9999));
        assertThrows(SellerNotFoundException.class, () -> auth.getSellerOrThrow(9999));

        AuctionService itemService = new AuctionService(new StandardBidValidationStrategy());
        itemService.addItem(new AuctionItem(1, "Desk", 1000.0));
        assertEquals("Desk", itemService.getItemOrThrow(1).getProductName());
        assertThrows(AuctionNotFoundException.class, () -> itemService.getItemOrThrow(404));
    }

    @Test
    @DisplayName("map() and flatMap() transform Optional values cleanly")
    void testMapAndFlatMap() {
        AuctionManager manager = new AuctionManager();

        Optional<String> mappedName = manager.findById(1001)
                .map(Auction::getProductName)
                .map(String::toUpperCase);
        assertEquals(Optional.of("MACBOOK PRO M3"), mappedName);

        Optional<String> flatMappedStore = manager.findById(1001)
                .flatMap(a -> Optional.ofNullable(a.getSeller()))
                .map(Seller::getStoreName);
        assertEquals(Optional.of("Ravi Electronics"), flatMappedStore);

        Optional<String> missingMapped = manager.findById(8888)
                .map(Auction::getProductName);
        assertTrue(missingMapped.isEmpty());
    }

    // =========================================================================
    // AUCTION DATE / TIME TESTS
    // =========================================================================

    @Test
    @DisplayName("Auction validates startTime and endTime ordering")
    void testAuctionStartAndEndValidation() {
        Seller seller = new Seller(1, "Ravi", "ravi@auction.com");
        LocalDateTime start = LocalDateTime.of(2026, 12, 2, 10, 0);
        LocalDateTime validEnd = start.plusHours(4);

        Auction valid = new Auction(10, "Laptop", "Electronics", seller, 10000.0, 12000.0, start, validEnd);
        assertEquals(Duration.ofHours(4), valid.getRemainingDuration(start));

        // End before start must throw IllegalArgumentException
        assertThrows(IllegalArgumentException.class, () ->
                new Auction(11, "BadAuction", "Electronics", seller, 1000.0, 1000.0, start, start.minusMinutes(10)));

        // Equal start and end must throw IllegalArgumentException
        assertThrows(IllegalArgumentException.class, () ->
                new Auction(12, "ZeroDuration", "Electronics", seller, 1000.0, 1000.0, start, start));

        assertThrows(IllegalArgumentException.class, () -> valid.setEndTime(start.minusMinutes(1)));
    }

    @Test
    @DisplayName("Active and expired auction checks behave deterministically")
    void testActiveAndExpiredAuctionChecks() {
        Seller seller = new Seller(1, "Ravi", "ravi@auction.com");
        LocalDateTime start = LocalDateTime.of(2026, 12, 2, 10, 0);
        LocalDateTime end = LocalDateTime.of(2026, 12, 2, 12, 0);

        Auction auction = new Auction(10, "Watch", "Watches", seller, 5000.0, 6000.0, start, end);
        auction.setStatus(ListingStatus.APPROVED);

        assertFalse(auction.isActiveAt(start.minusMinutes(1))); // Not started yet
        assertTrue(auction.isActiveAt(start.plusMinutes(30)));  // Active
        assertFalse(auction.isActiveAt(end.plusSeconds(1)));    // Expired
        assertEquals(Duration.ZERO, auction.getRemainingDuration(end.plusMinutes(5)));
    }

    @Test
    @DisplayName("BiddingService uses injected Clock for bid timestamps and preserves anti-sniping")
    void testBiddingServiceWithFixedClockAndAntiSniping() {
        ZoneId ist = ZoneId.of("Asia/Kolkata");
        Instant fixedInstant = LocalDateTime.of(2026, 12, 2, 11, 59, 0).atZone(ist).toInstant();
        Clock fixedClock = Clock.fixed(fixedInstant, ist);

        BiddingService biddingService = new BiddingService(fixedClock);
        Seller seller = new Seller(1, "Ravi", "ravi@auction.com");
        Bidder bidder = new Bidder(201, "Krishna", "k@auction.com", 50000.0);

        LocalDateTime start = LocalDateTime.of(2026, 12, 2, 10, 0, 0);
        LocalDateTime end = LocalDateTime.of(2026, 12, 2, 12, 0, 0);
        Auction auction = new Auction(501, "Camera", "Electronics", seller, 10000.0, 12000.0, start, end);
        biddingService.registerAuction(auction);

        // Bid placed using fixedClock (11:59:00 -> within 2-minute anti-sniping window!)
        BidResult result = biddingService.placeBid(501, bidder, 10000.0);
        assertTrue(result.isSuccess());
        assertTrue(result.isDeadlineExtended());
        assertEquals(LocalDateTime.of(2026, 12, 2, 11, 59, 0), result.getPlacedBid().getBidTime());
        assertEquals(end.plusMinutes(5), result.getNewDeadline());

        // Missing auction returns failure result cleanly (and Optional lookup is empty)
        assertTrue(biddingService.findAuctionById(999).isEmpty());
        assertThrows(AuctionNotFoundException.class, () -> biddingService.setProxyBid(999, 201, 20000.0));
    }
}
