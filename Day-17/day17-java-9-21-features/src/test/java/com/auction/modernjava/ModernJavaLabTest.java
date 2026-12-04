package com.auction.modernjava;

import com.auction.model.AuctionCloseResult;
import com.auction.model.AuctionCloseStatus;
import com.auction.model.BidResult;
import com.auction.model.ListingStatus;
import com.auction.repository.InMemoryBidRepository;
import com.auction.service.AuctionAsyncService;
import com.auction.service.AuctionManager;
import com.auction.service.SubscriptionCalculator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Day 17 - Java 9-21 Features & Auction Refactoring Tests")
public class ModernJavaLabTest {

    @Test
    @DisplayName("Records validate inputs via compact constructors and provide equality and toString")
    void testRecordsAndCompactConstructors() {
        var c1 = new Circle(5.0);
        var c2 = new Circle(5.0);
        assertEquals(c1, c2);
        assertEquals(c1.hashCode(), c2.hashCode());
        assertTrue(c1.toString().contains("5.0"));
        assertEquals(5.0, c1.radius());

        assertThrows(IllegalArgumentException.class, () -> new Circle(0));
        assertThrows(IllegalArgumentException.class, () -> new Rectangle(-2, 4));
        assertThrows(IllegalArgumentException.class, () -> new Triangle(3, -1));

        var inv = new Invoice("  INV-101  ", "  Krishna  ", LocalDate.of(2026, 12, 4),
                "  MacBook Pro  ", 2, 50000.0, InvoiceStatus.PAID);
        assertEquals("INV-101", inv.invoiceNumber());
        assertEquals("Krishna", inv.customerName());
        assertEquals(100000.0, inv.totalAmount(), 0.001);
        assertThrows(IllegalArgumentException.class,
                () -> new Invoice("   ", "Name", LocalDate.now(), "Item", 1, 100.0, InvoiceStatus.PAID));
    }

    @Test
    @DisplayName("Sealed Shape interface and Java 21 pattern-matching switch & instanceof calculate areas")
    void testSealedShapePatternMatching() {
        assertTrue(Shape.class.isSealed());
        assertEquals(3, Shape.class.getPermittedSubclasses().length);

        Shape circle = new Circle(3.0);
        Shape rect = new Rectangle(4.0, 5.0);
        Shape tri = new Triangle(6.0, 4.0);

        assertEquals(Math.PI * 9.0, ModernJavaLab.calculateArea(circle), 0.0001);
        assertEquals(20.0, ModernJavaLab.calculateArea(rect), 0.0001);
        assertEquals(12.0, ModernJavaLab.calculateArea(tri), 0.0001);

        assertTrue(ModernJavaLab.describeShapeWithInstanceof(circle).contains("radius 3.00"));
        assertTrue(ModernJavaLab.describeShapeWithInstanceof(rect).contains("4.00 x 5.00"));
        assertTrue(ModernJavaLab.describeShapeWithInstanceof(tri).contains("base=6.00"));
    }

    @Test
    @DisplayName("Switch expression maps InvoiceStatus and Text Block builds formatted invoice email")
    void testSwitchExpressionAndTextBlockEmail() {
        assertEquals("Payment confirmed - ready for dispatch",
                ModernJavaLab.describeInvoiceStatus(InvoiceStatus.PAID));
        assertEquals("Payment awaiting completion - reminder sent",
                ModernJavaLab.describeInvoiceStatus(InvoiceStatus.PENDING));
        assertEquals("Payment awaiting completion - reminder sent",
                ModernJavaLab.describeInvoiceStatus(InvoiceStatus.OVERDUE));
        assertEquals("Invoice voided - no payment required",
                ModernJavaLab.describeInvoiceStatus(InvoiceStatus.CANCELLED));

        var invoice = new Invoice("INV-2026-1001", "Krishna Kumar",
                LocalDate.of(2026, 12, 4), "MacBook Pro M3", 1, 145000.0, InvoiceStatus.PAID);
        String email = ModernJavaLab.buildInvoiceEmail(invoice);

        assertTrue(email.contains("INV-2026-1001"));
        assertTrue(email.contains("Krishna Kumar"));
        assertTrue(email.contains("MacBook Pro M3"));
        assertTrue(email.contains("145,000.00"));
        assertTrue(email.lines().count() >= 10);
    }

    @Test
    @DisplayName("Immutable List.of, Set.of, Map.of throw UnsupportedOperationException and reject nulls")
    void testImmutableCollections() {
        List<String> list = List.of("A", "B");
        Set<String> set = Set.of("UPI", "CARD");
        Map<String, Integer> map = Map.of("ONE", 1, "TWO", 2);

        assertThrows(UnsupportedOperationException.class, () -> list.add("C"));
        assertThrows(UnsupportedOperationException.class, () -> set.remove("UPI"));
        assertThrows(UnsupportedOperationException.class, () -> map.put("THREE", 3));
        assertThrows(NullPointerException.class, () -> List.of("A", null));
    }

    @Test
    @DisplayName("Modern String APIs isBlank, strip, lines, and repeat work as expected")
    void testModernStringApis() {
        assertEquals("Laptop", ModernJavaLab.cleanUserInput("  \u2000 Laptop \t "));
        assertThrows(IllegalArgumentException.class, () -> ModernJavaLab.cleanUserInput("   \t\n "));
        assertTrue("  \t ".isBlank());
        assertEquals(List.of("L1", "L2"), "L1\nL2".lines().toList());
        assertEquals("===", "=".repeat(3));
    }

    @Test
    @DisplayName("Auction system refactorings: Record DTOs, switch guidance, Text Block template, immutable Set.of()")
    void testAuctionSystemModernJavaRefactorings() {
        assertTrue(AuctionCloseResult.class.isRecord());
        assertTrue(BidResult.class.isRecord());

        var closeResult = new AuctionCloseResult(1001, AuctionCloseStatus.SOLD,
                145000.0, 140000.0, 103, "Krishna", "Sold");
        assertTrue(closeResult.isSold());
        assertEquals(145000.0, closeResult.getFinalPrice());

        assertTrue(ListingStatus.APPROVED.getLifecycleGuidance().contains("Live for bidding"));
        assertThrows(UnsupportedOperationException.class,
                () -> AuctionManager.SUPPORTED_CATEGORIES.add("Vehicles"));

        var manager = new AuctionManager();
        var asyncService = new AuctionAsyncService(
                manager, new InMemoryBidRepository(), new SubscriptionCalculator());
        var report = asyncService.prepareAuctionBriefingAsync(1001, LocalDateTime.now()).join();
        assertTrue(report.notificationPreview().contains("[NOTIFICATION]"));
        assertTrue(report.notificationPreview().contains("Guidance"));
    }
}
