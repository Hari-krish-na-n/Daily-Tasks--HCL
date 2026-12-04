package com.auction.modernjava;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Day 17 Main Lab: Shape & Invoice Lab demonstrating Java 9-21 features
 * (standard non-preview syntax compiled for Java 21).
 *
 * Covers:
 * - Part A: Sealed interface Shape + Records (Circle, Rectangle, Triangle) + Pattern Matching (instanceof & switch)
 * - Part B: Invoice Record + Switch Expression + Text Block email template + lines()
 * - Part C: Immutable Collections (List.of, Set.of, Map.of) & UnsupportedOperationException / null rejection
 * - Part D: Modern String APIs (isBlank, strip, lines, repeat)
 * - Part E: var local variable type inference guidelines
 */
public class ModernJavaLab {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd MMM yyyy");

    public static void main(String[] args) {
        String banner = "=".repeat(65);
        System.out.println(banner);
        System.out.println("   DAY 17 LAB: JAVA 9-21 FEATURES & MODERN APIS (SHAPE & INVOICE)");
        System.out.println(banner);

        runShapeLab();
        runInvoiceEmailLab();
        runImmutableCollectionsLab();
        runModernStringApiLab();
        runVarGuidelinesLab();
    }

    // =========================================================================
    // PART A: SEALED SHAPE HIERARCHY, RECORDS, AND PATTERN MATCHING
    // =========================================================================

    /**
     * Java 21 Pattern Matching for switch over sealed Shape interface.
     * Because Shape is sealed and permits ONLY Circle, Rectangle, Triangle,
     * the compiler proves exhaustiveness without needing a default branch.
     */
    public static double calculateArea(Shape shape) {
        return switch (shape) {
            case Circle c -> Math.PI * c.radius() * c.radius();
            case Rectangle r -> r.width() * r.height();
            case Triangle t -> 0.5 * t.base() * t.height();
        };
    }

    /**
     * Pattern Matching for instanceof (standard since Java 16) — no explicit cast needed.
     */
    public static String describeShapeWithInstanceof(Shape shape) {
        if (shape instanceof Circle c) {
            return String.format("Circle with radius %.2f", c.radius());
        } else if (shape instanceof Rectangle r) {
            return String.format("Rectangle %.2f x %.2f", r.width(), r.height());
        } else if (shape instanceof Triangle t) {
            return String.format("Triangle base=%.2f, height=%.2f", t.base(), t.height());
        }
        return "Unknown Shape";
    }

    public static void runShapeLab() {
        System.out.println("\n--- Part A: Sealed Shape Hierarchy, Records & Pattern Matching ---");
        var circle = new Circle(5.0);
        var rectangle = new Rectangle(4.0, 6.0);
        var triangle = new Triangle(8.0, 3.0);

        // Demonstrate record equality & toString()
        var duplicateCircle = new Circle(5.0);
        System.out.println("   Record toString(): " + circle);
        System.out.println("   Record equals() & hashCode() match? "
                + (circle.equals(duplicateCircle) && circle.hashCode() == duplicateCircle.hashCode()));

        List<Shape> shapes = List.of(circle, rectangle, triangle);
        for (Shape shape : shapes) {
            System.out.printf("   %-34s | Area = %.2f%n",
                    describeShapeWithInstanceof(shape), calculateArea(shape));
        }

        // Compact constructor validation check
        try {
            new Circle(-3.0);
        } catch (IllegalArgumentException ex) {
            System.out.println("   Compact constructor rejected invalid Circle(-3): " + ex.getMessage());
        }
    }

    // =========================================================================
    // PART B: INVOICE RECORD, SWITCH EXPRESSION & TEXT BLOCK EMAIL TEMPLATE
    // =========================================================================

    /**
     * Modern switch expression mapping InvoiceStatus with arrow syntax & multiple labels.
     */
    public static String describeInvoiceStatus(InvoiceStatus status) {
        return switch (status) {
            case PAID -> "Payment confirmed - ready for dispatch";
            case PENDING, OVERDUE -> "Payment awaiting completion - reminder sent";
            case CANCELLED -> "Invoice voided - no payment required";
        };
    }

    /**
     * Generates a formatted multiline invoice notification using Java Text Blocks (""").
     */
    public static String buildInvoiceEmail(Invoice invoice) {
        String statusDescription = describeInvoiceStatus(invoice.status());
        return """
                Subject: Auction Invoice %s - %s
                ------------------------------------------------------------
                Dear %s,

                Thank you for participating in the Online Auction System.
                Here are your invoice details:
                  Invoice Number : %s
                  Invoice Date   : %s
                  Item           : %s (Qty: %d)
                  Total Amount   : INR %,.2f
                  Payment Status : %s (%s)

                Regards,
                Online Auction Billing Team
                ------------------------------------------------------------
                """.formatted(
                invoice.invoiceNumber(),
                invoice.status(),
                invoice.customerName(),
                invoice.invoiceNumber(),
                invoice.invoiceDate().format(DATE_FORMAT),
                invoice.itemDescription(),
                invoice.quantity(),
                invoice.totalAmount(),
                invoice.status(),
                statusDescription
        );
    }

    public static void runInvoiceEmailLab() {
        System.out.println("\n--- Part B: Invoice Record, Switch Expression & Text Block Email ---");
        var invoice = new Invoice(
                "INV-2026-1001",
                "Krishna Kumar",
                LocalDate.of(2026, 12, 4),
                "MacBook Pro M3",
                1,
                145000.0,
                InvoiceStatus.PAID
        );

        String email = buildInvoiceEmail(invoice);
        // Process multiline email with String.lines()
        long lineCount = email.lines().count();
        System.out.println("   Generated Email (" + lineCount + " lines processed via String.lines()):");
        email.lines().forEach(line -> System.out.println("   " + line));
    }

    // =========================================================================
    // PART C: IMMUTABLE COLLECTIONS (List.of, Set.of, Map.of)
    // =========================================================================

    public static void runImmutableCollectionsLab() {
        System.out.println("\n--- Part C: Immutable Collections (List.of, Set.of, Map.of) ---");

        List<String> invoiceItems = List.of("MacBook Pro M3", "USB-C Hub", "Laptop Sleeve");
        Set<String> supportedPayments = Set.of("UPI", "CARD", "NETBANKING");
        Map<InvoiceStatus, String> statusDescriptions = Map.of(
                InvoiceStatus.PAID, "Settled in full",
                InvoiceStatus.PENDING, "Awaiting buyer payment",
                InvoiceStatus.OVERDUE, "Past payment deadline",
                InvoiceStatus.CANCELLED, "Order cancelled"
        );

        System.out.println("   List.of() items:            " + invoiceItems);
        System.out.println("   Set.of() payment methods:   " + supportedPayments);
        System.out.println("   Map.of() status map keys:   " + statusDescriptions.keySet());

        try {
            invoiceItems.add("Unauthorized Item");
        } catch (UnsupportedOperationException ex) {
            System.out.println("   Modifying List.of() threw UnsupportedOperationException (immutable by design).");
        }

        try {
            List.of("Valid", null);
        } catch (NullPointerException ex) {
            System.out.println("   List.of() rejected null element with NullPointerException.");
        }
    }

    // =========================================================================
    // PART D: MODERN STRING APIS (isBlank, strip, lines, repeat)
    // =========================================================================

    public static String cleanUserInput(String rawInput) {
        if (rawInput == null || rawInput.isBlank()) {
            throw new IllegalArgumentException("Input cannot be empty or whitespace-only.");
        }
        return rawInput.strip();
    }

    public static void runModernStringApiLab() {
        System.out.println("\n--- Part D: Modern String APIs (isBlank, strip, lines, repeat) ---");
        String divider = "-".repeat(55);
        System.out.println("   repeat(): " + divider);

        String messyInput = "  \u2000  MacBook Pro M3  \t ";
        String cleaned = cleanUserInput(messyInput);
        System.out.println("   strip():   '" + messyInput + "' -> '" + cleaned + "'");
        System.out.println("   isBlank(): '   \\t  ' isBlank? " + "   \t  ".isBlank());

        String multilineNote = "Line 1: Payment verified\nLine 2: Dispatch scheduled\nLine 3: Tracking sent";
        System.out.println("   lines():   " + multilineNote.lines().toList());
    }

    // =========================================================================
    // PART E: var LOCAL VARIABLE TYPE INFERENCE GUIDELINES
    // =========================================================================

    public static void runVarGuidelinesLab() {
        System.out.println("\n--- Part E: var Local Variable Type Inference Guidelines ---");
        var total = 145000.0;                  // inferred as double
        var items = List.of("Laptop", "Mouse"); // inferred as List<String>
        var statusMap = Map.of("PAID", 1, "PENDING", 2);

        System.out.println("   var total (inferred double): " + total);
        System.out.println("   var items (inferred List<String>): " + items);
        for (var entry : statusMap.entrySet()) {
            System.out.println("   var loop entry: " + entry.getKey() + " -> " + entry.getValue());
        }
        System.out.println("   Guideline: Use var ONLY for local variables with clear initializers (never fields or params).");
    }
}
