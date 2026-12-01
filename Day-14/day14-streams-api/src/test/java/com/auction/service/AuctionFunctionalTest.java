package com.auction.service;

import com.auction.model.Auction;
import com.auction.model.AuctionItem;
import com.auction.model.AuctionRole;
import com.auction.model.Bid;
import com.auction.model.Bidder;
import com.auction.model.ListingStatus;
import com.auction.model.Seller;
import com.auction.model.User;
import com.auction.repository.BidRepository;
import com.auction.repository.CrudRepository;
import com.auction.repository.InMemoryBidRepository;
import com.auction.repository.InMemoryRepository;
import com.auction.strategy.BidValidationStrategy;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Day 13 - Online Auction System Functional Programming Integration Tests")
public class AuctionFunctionalTest {

    @Test
    @DisplayName("AuthService EnumMap role factories, Predicate filtering, Consumer, and Supplier work correctly")
    void testAuthServiceFunctionalEnhancements() {
        AuthService auth = new AuthService();
        User newSeller = auth.registerUser("neha_s", "pass1234", "Neha", "neha@auction.com",
                AuctionRole.SELLER, "Neha Antiques", 0.0);
        assertInstanceOf(Seller.class, newSeller);

        List<User> bidders = auth.findUsers(u -> u.getRole() == AuctionRole.BIDDER);
        assertEquals(2, bidders.size());

        List<String> sellerNames = new ArrayList<>();
        auth.processUsers(u -> u.getRole() == AuctionRole.SELLER, u -> sellerNames.add(u.getName()));
        assertTrue(sellerNames.contains("Neha"));

        User guest = auth.getDefaultGuestSupplier().get();
        assertEquals(AuctionRole.GUEST, guest.getRole());
    }

    @Test
    @DisplayName("AuctionManager Predicate composition, Method Reference, Comparator sorting, and Mapper work")
    void testAuctionManagerFunctionalMethods() {
        AuctionManager manager = new AuctionManager();

        List<Auction> approved = manager.getApprovedAuctions();
        assertEquals(1, approved.size());
        assertEquals("MacBook Pro M3", approved.get(0).getProductName());

        Predicate<Auction> electronics = a -> "Electronics".equalsIgnoreCase(a.getCategory());
        Predicate<Auction> above20k = a -> a.getStartingPrice() >= 20000.0;
        List<String> names = manager.mapAuctions(electronics.and(above20k), Auction::getProductName);
        assertEquals(List.of("MacBook Pro M3"), names);

        List<Auction> sortedByPriceDesc = manager.getAuctionsSorted(
                Comparator.comparingDouble(Auction::getStartingPrice).reversed());
        assertEquals("MacBook Pro M3", sortedByPriceDesc.get(0).getProductName());
        assertEquals("Replica Luxury Watch", sortedByPriceDesc.get(sortedByPriceDesc.size() - 1).getProductName());
    }

    @Test
    @DisplayName("AuctionService accepts lambda BidValidationStrategy, Consumer notifier, and Predicate filter")
    void testAuctionServiceWithLambdaStrategy() {
        List<String> notifications = new ArrayList<>();
        BidValidationStrategy lambdaRule = (item, bidder, amount) ->
                item.isActive() && amount >= item.getCurrentBid() + 1000.0 && bidder.getMaxBudget() >= amount;

        AuctionService service = new AuctionService(lambdaRule, null, notifications::add);
        service.addItem(new AuctionItem(1, "4K Monitor", 20000.0));
        service.addItem(new AuctionItem(2, "Desk Stand", 2000.0));

        Bidder bidder = new Bidder(10, "Krishna", "k@auction.com", 50000.0);

        assertFalse(service.placeBid(1, bidder, 20500.0)); // Fails +1000 rule
        assertTrue(service.placeBid(1, bidder, 21500.0));  // Passes +1000 rule
        assertFalse(notifications.isEmpty());
        assertEquals("LambdaBidValidation", service.getActiveStrategyName());

        List<AuctionItem> expensive = service.findItems(item -> item.getCurrentBid() >= 10000.0);
        assertEquals(1, expensive.size());
        assertNotNull(service.getDefaultItemSupplier().get());
    }

    @Test
    @DisplayName("BiddingService Consumer listener and Predicate filter capture bid events accurately")
    void testBiddingServiceFunctionalHooks() {
        BiddingService biddingService = new BiddingService();
        Seller seller = new Seller(1, "Ravi", "ravi@auction.com");
        LocalDateTime start = LocalDateTime.of(2026, 12, 1, 10, 0);
        LocalDateTime end = start.plusHours(2);
        Auction auction = new Auction(100, "Camera", "Electronics", seller, 10000.0, 12000.0, start, end);
        biddingService.registerAuction(auction);

        List<Bid> capturedEvents = new ArrayList<>();
        biddingService.setOnBidPlacedListener(capturedEvents::add);

        Bidder b1 = new Bidder(201, "Krishna", "k@auction.com", 50000.0);
        Bidder b2 = new Bidder(202, "Meera", "m@auction.com", 50000.0);
        biddingService.setProxyBid(100, b2.getId(), 15000.0);

        biddingService.placeBid(100, b1, 10000.0, start.plusMinutes(10));

        assertEquals(2, capturedEvents.size()); // manual bid + proxy bid
        List<Bid> proxyOnly = biddingService.getBidsMatching(100, Bid::isProxy);
        assertEquals(1, proxyOnly.size());
        assertTrue(proxyOnly.get(0).isProxy());
    }

    @Test
    @DisplayName("AuctionFulfillmentService Function summaries, Predicate/Consumer processing, and Supplier")
    void testFulfillmentServiceFunctionalMethods() {
        CrudRepository<Auction, Integer> auctionRepo = new InMemoryRepository<>(Auction::getId);
        BidRepository bidRepo = new InMemoryBidRepository();
        AuctionFulfillmentService fulfillment = new AuctionFulfillmentService(auctionRepo, bidRepo);

        Seller seller = new Seller(1, "Ravi", "ravi@auction.com");
        Auction a1 = new Auction(1, "Laptop", "Electronics", seller, 10000.0, 12000.0,
                LocalDateTime.now().minusHours(2), LocalDateTime.now().minusMinutes(1));
        a1.setStatus(ListingStatus.APPROVED);
        auctionRepo.save(a1);
        bidRepo.save(new Bid(1, 1, 201, "Winner", 15000.0, LocalDateTime.now().minusMinutes(5)));

        fulfillment.closeAuction(1, LocalDateTime.now());
        List<String> summaries = fulfillment.getSettlementSummaries(
                s -> "Auction #" + s.getAuctionId() + " -> Gross " + s.getGrossAmount());
        assertEquals(1, summaries.size());
        assertTrue(summaries.get(0).contains("15000.0"));

        List<Integer> unpaidIds = new ArrayList<>();
        fulfillment.processMatchingSettlements(s -> !s.isPaid(), s -> unpaidIds.add(s.getId()));
        assertEquals(1, unpaidIds.size());
        assertTrue(fulfillment.createDefaultCloseMessageSupplier(99).get().contains("Auction #99"));
    }
}
