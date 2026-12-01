package com.auction.functional;

import com.auction.model.Bidder;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

/**
 * Day 13 Main Practice File: Functional Programming & Product Filter Engine.
 *
 * Covers:
 * A. Lambda expressions (0, 1, multiple params; void vs return; effectively final capture; anonymous class replacement)
 * B. Built-in functional interfaces (Predicate, Function, Consumer, Supplier)
 * C. Predicate composition (and, or, negate) in a Product Filter Engine
 * D. Function composition (andThen, compose)
 * E. All four Method Reference types
 * F. Custom @FunctionalInterface (BidValidator) with lambda implementations
 */
public class FilterEngine {

    /**
     * Custom functional interface matching Product's 5-arg constructor for constructor reference demo.
     */
    @FunctionalInterface
    public interface ProductFactory {
        Product create(int id, String name, String category, double price, boolean inStock);
    }

    /**
     * Helper class used to demonstrate bound instance method references (object::instanceMethod).
     */
    public static class CurrencyFormatter {
        private final String currencyCode;

        public CurrencyFormatter(String currencyCode) {
            this.currencyCode = currencyCode;
        }

        public String format(double amount) {
            return String.format("%s %,.2f", currencyCode, amount);
        }
    }

    public static void main(String[] args) {
        System.out.println("=================================================================");
        System.out.println("   DAY 13: FUNCTIONAL PROGRAMMING & PRODUCT FILTER ENGINE");
        System.out.println("=================================================================");

        List<Product> catalog = createSampleCatalog();

        demonstrateLambdaExpressions(catalog);
        demonstrateBuiltInFunctionalInterfaces(catalog);
        demonstratePredicateComposition(catalog);
        demonstrateFunctionComposition(catalog);
        demonstrateMethodReferences(catalog);
        demonstrateCustomFunctionalInterface();

        System.out.println("\n--- FilterEngine Demonstration Complete ---");
    }

    public static List<Product> createSampleCatalog() {
        List<Product> products = new ArrayList<>();
        products.add(new Product(101, "MacBook Pro M3", "Electronics", 145000.0, true));
        products.add(new Product(102, "Sony WH-1000XM5", "Electronics", 24000.0, true));
        products.add(new Product(103, "Vintage Rolex Submariner", "Watches", 320000.0, false));
        products.add(new Product(104, "1965 Silver Coin Set", "Collectibles", 15000.0, true));
        products.add(new Product(105, "Canon EOS R6 Camera", "Electronics", 185000.0, false));
        products.add(new Product(106, "Signed Cricket Bat", "Collectibles", 42000.0, true));
        products.add(new Product(107, "Mechanical Keyboard", "Electronics", 8500.0, true));
        products.add(new Product(108, "Antique Brass Compass", "Collectibles", 6500.0, true));
        return products;
    }

    // =========================================================================
    // A. LAMBDA EXPRESSIONS
    // =========================================================================

    public static void demonstrateLambdaExpressions(List<Product> catalog) {
        System.out.println("\n--- A. Lambda Expressions ---");

        // 1. Zero-parameter lambda (no return value - Runnable)
        Runnable printHeader = () -> System.out.println("   [Auction Feed] Live catalog scan initiated...");
        printHeader.run();

        // 2. Zero-parameter lambda (with return value - Supplier)
        Supplier<String> auctionCodeGenerator = () -> "AUC-2026-LIVE";
        System.out.println("   Generated Auction Session Code: " + auctionCodeGenerator.get());

        // 3. Single-parameter lambda (without return value - Consumer)
        Consumer<String> bidNotifier = message -> System.out.println("   [BID NOTICE] " + message);
        bidNotifier.accept("New listing added to Electronics category.");

        // 4. Multiple-parameter lambda (expression body returning a value - BiFunction)
        BiFunction<Double, Double, Double> computeBuyerTotal =
                (winningBid, feePercent) -> winningBid + (winningBid * feePercent / 100.0);
        System.out.printf("   Buyer Total (Bid INR 50,000 + 5%% fee): INR %,.2f%n",
                computeBuyerTotal.apply(50000.0, 5.0));

        // 5. Block lambda with explicit 'return' statement
        BiFunction<Double, Double, String> reserveCheckMessage = (bid, reserve) -> {
            if (bid >= reserve) {
                return "RESERVE MET (Eligible for SALE)";
            }
            double shortfall = reserve - bid;
            return String.format("RESERVE NOT MET (Short by INR %,.2f)", shortfall);
        };
        System.out.println("   Reserve Check (145k vs 140k): " + reserveCheckMessage.apply(145000.0, 140000.0));

        // 6. Effectively final variable capture
        // 'maxBudgetLimit' is not declared 'final', but it is never reassigned after initialization,
        // so it is "effectively final" and can be captured safely inside a lambda.
        double maxBudgetLimit = 25000.0;
        Predicate<Double> withinBidderBudget = bid -> bid <= maxBudgetLimit;
        System.out.println("   Is bid INR 18,000 within effectively-final budget (25,000)? " + withinBidderBudget.test(18000.0));
        System.out.println("   Is bid INR 30,000 within effectively-final budget (25,000)? " + withinBidderBudget.test(30000.0));

        // 7. Replacing an anonymous inner class with a lambda expression
        /*
         * Before (Anonymous Inner Class):
         * Comparator<Product> byPriceAnon = new Comparator<Product>() {
         *     @Override
         *     public int compare(Product p1, Product p2) {
         *         return Double.compare(p1.getPrice(), p2.getPrice());
         *     }
         * };
         */
        // After (Lambda Expression — and can be further simplified to Comparator.comparingDouble(Product::getPrice)):
        Comparator<Product> byPriceAsc = (p1, p2) -> Double.compare(p1.getPrice(), p2.getPrice());
        List<Product> sorted = new ArrayList<>(catalog);
        sorted.sort(byPriceAsc);
        System.out.println("   Lowest-priced product (sorted via lambda Comparator): " + sorted.get(0).getName()
                + " (INR " + String.format("%,.2f", sorted.get(0).getPrice()) + ")");
    }

    // =========================================================================
    // B. BUILT-IN FUNCTIONAL INTERFACES
    // =========================================================================

    public static void demonstrateBuiltInFunctionalInterfaces(List<Product> catalog) {
        System.out.println("\n--- B. Built-in Functional Interfaces (Predicate, Function, Consumer, Supplier) ---");

        // 1. Predicate<T>: tests a condition -> boolean
        Predicate<Product> isHighValue = p -> p.getPrice() >= 40000.0;

        // 2. Function<T, R>: transforms T -> R
        Function<Product, String> toDisplayLabel =
                p -> String.format("%s (%s) - INR %,.2f", p.getName(), p.getCategory(), p.getPrice());

        // 3. Consumer<T>: performs an action on T -> void
        Consumer<String> printBullet = line -> System.out.println("   * " + line);

        // 4. Supplier<T>: supplies a T with no input
        Supplier<Product> fallbackProductSupplier = createDefaultProductSupplier();

        System.out.println("   High-value catalog items (>= INR 40,000):");
        for (Product product : catalog) {
            if (isHighValue.test(product)) {
                printBullet.accept(toDisplayLabel.apply(product));
            }
        }
        System.out.println("   Supplier fallback product: " + fallbackProductSupplier.get());
    }

    public static Supplier<Product> createDefaultProductSupplier() {
        return Product::new;
    }

    // =========================================================================
    // C. PREDICATE COMPOSITION (PRODUCT FILTER ENGINE)
    // =========================================================================

    public static Predicate<Product> priceBetween(double minPrice, double maxPrice) {
        return p -> p.getPrice() >= minPrice && p.getPrice() <= maxPrice;
    }

    public static Predicate<Product> hasCategory(String category) {
        return p -> p.getCategory().equalsIgnoreCase(category);
    }

    public static Predicate<Product> isInStock() {
        // Method reference replaces: p -> p.isInStock()
        return Product::isInStock;
    }

    public static List<Product> filterProducts(List<Product> products, Predicate<Product> condition) {
        Objects.requireNonNull(products, "Product list cannot be null");
        Objects.requireNonNull(condition, "Filter predicate cannot be null");

        List<Product> matches = new ArrayList<>();
        for (Product product : products) {
            if (product != null && condition.test(product)) {
                matches.add(product);
            }
        }
        return matches;
    }

    public static void demonstratePredicateComposition(List<Product> catalog) {
        System.out.println("\n--- C. Predicate Composition (and, or, negate) ---");

        Predicate<Product> inStock = isInStock();
        Predicate<Product> electronics = hasCategory("Electronics");
        Predicate<Product> collectibles = hasCategory("Collectibles");
        Predicate<Product> midRange = priceBetween(10000.0, 150000.0);

        // 1. and(): In-stock Electronics between INR 10,000 and INR 150,000
        Predicate<Product> inStockMidRangeElectronics = inStock.and(electronics).and(midRange);
        printFiltered("1. In-Stock Electronics (INR 10k - 150k) [and()]",
                filterProducts(catalog, inStockMidRangeElectronics));

        // 2. or(): Electronics OR Collectibles that are in stock
        Predicate<Product> electronicsOrCollectiblesInStock = electronics.or(collectibles).and(inStock);
        printFiltered("2. In-Stock Electronics OR Collectibles [or() + and()]",
                filterProducts(catalog, electronicsOrCollectiblesInStock));

        // 3. negate(): Out-of-stock products
        Predicate<Product> outOfStock = inStock.negate();
        printFiltered("3. Out-of-Stock Products [negate()]",
                filterProducts(catalog, outOfStock));

        // 4. Combined negate() + and(): In-stock items NOT in Electronics
        Predicate<Product> inStockNonElectronics = inStock.and(electronics.negate());
        printFiltered("4. In-Stock Non-Electronics [and() + negate()]",
                filterProducts(catalog, inStockNonElectronics));
    }

    private static void printFiltered(String heading, List<Product> items) {
        System.out.println("   " + heading + " (" + items.size() + " found):");
        // Consumer using method reference FilterEngine::formatProductLine
        items.forEach(p -> System.out.println("      - " + formatProductLine(p)));
    }

    // =========================================================================
    // D. FUNCTION COMPOSITION (andThen, compose)
    // =========================================================================

    public static Function<Product, String> buildDiscountedDescriptionChain(double discountPercent) {
        Function<Product, Double> getPrice = Product::getPrice;
        Function<Double, Double> applyDiscount = price -> price * (1.0 - discountPercent / 100.0);
        Function<Double, String> formatPrice = price -> String.format("Discounted Auction Floor: INR %,.2f", price);

        // andThen: getPrice -> applyDiscount -> formatPrice (left-to-right execution)
        return getPrice.andThen(applyDiscount).andThen(formatPrice);
    }

    public static Function<Double, String> buildTaxedPriceFormatterCompose(double gstPercent) {
        Function<Double, Double> addGst = amount -> amount * (1.0 + gstPercent / 100.0);
        Function<Double, String> formatInr = amount -> String.format("Final Invoice (incl. %.0f%% GST): INR %,.2f", gstPercent, amount);

        // compose: executes addGst FIRST, then passes result into formatInr
        return formatInr.compose(addGst);
    }

    public static void demonstrateFunctionComposition(List<Product> catalog) {
        System.out.println("\n--- D. Function Composition (andThen & compose) ---");

        Function<Product, String> tenPercentOffChain = buildDiscountedDescriptionChain(10.0);
        Function<Double, String> gstInvoiceChain = buildTaxedPriceFormatterCompose(18.0);

        Product sample = catalog.get(0); // MacBook Pro M3 - 145,000
        System.out.println("   Product: " + sample.getName() + " (Original: INR " + String.format("%,.2f", sample.getPrice()) + ")");
        System.out.println("   andThen() result: " + tenPercentOffChain.apply(sample));
        System.out.println("   compose() result: " + gstInvoiceChain.apply(sample.getPrice()));
    }

    // =========================================================================
    // E. METHOD REFERENCES (ALL 4 TYPES)
    // =========================================================================

    /**
     * Static helper method used for ClassName::staticMethod reference.
     */
    public static String formatProductLine(Product product) {
        return String.format("#%d %s [%s] - INR %,.2f (%s)",
                product.getProductId(), product.getName(), product.getCategory(),
                product.getPrice(), product.isInStock() ? "In Stock" : "Out of Stock");
    }

    public static void demonstrateMethodReferences(List<Product> catalog) {
        System.out.println("\n--- E. Method References (All 4 Types) ---");

        // 1. Static method reference: ClassName::staticMethod
        // Replaces lambda: p -> FilterEngine.formatProductLine(p)
        Function<Product, String> staticFormatter = FilterEngine::formatProductLine;
        System.out.println("   1. Static Method Reference: " + staticFormatter.apply(catalog.get(1)));

        // 2. Instance method reference of a particular object: object::instanceMethod
        // Replaces lambda: amount -> inrFormatter.format(amount)
        CurrencyFormatter inrFormatter = new CurrencyFormatter("INR");
        Function<Double, String> boundInstanceRef = inrFormatter::format;
        System.out.println("   2. Bound Instance Method Reference: " + boundInstanceRef.apply(catalog.get(1).getPrice()));

        // 3. Instance method reference of an arbitrary object of a particular type: ClassName::instanceMethod
        // Replaces lambda: p -> p.getName() and s -> s.toUpperCase()
        Function<Product, String> getNameRef = Product::getName;
        Function<String, String> upperRef = String::toUpperCase;
        System.out.println("   3. Arbitrary Object Instance Method Reference: "
                + getNameRef.andThen(upperRef).apply(catalog.get(1)));

        // 4. Constructor reference: ClassName::new
        // Replaces lambda: () -> new Product() and (id, name, cat, price, stock) -> new Product(...)
        Supplier<Product> noArgConstructorRef = Product::new;
        ProductFactory fullConstructorRef = Product::new;
        Product defaultProduct = noArgConstructorRef.get();
        Product customProduct = fullConstructorRef.create(199, "Wireless Mouse", "Electronics", 2500.0, true);
        System.out.println("   4. Constructor Reference (no-arg): " + defaultProduct);
        System.out.println("      Constructor Reference (5-arg):  " + customProduct);
    }

    // =========================================================================
    // F. CUSTOM @FunctionalInterface (BidValidator)
    // =========================================================================

    public static void demonstrateCustomFunctionalInterface() {
        System.out.println("\n--- F. Custom @FunctionalInterface (BidValidator) ---");

        Bidder verifiedBidder = new Bidder(201, "krishna", "pass", "Krishna", "krishna@auction.com", 100000.0);
        verifiedBidder.incrementBidCount(); // 1 prior bid -> verified
        Bidder newBidder = new Bidder(202, "newbie", "pass", "Aarav", "aarav@auction.com", 20000.0);

        // Rule 1: Using static factory method on @FunctionalInterface
        BidValidator minIncrementRule = BidValidator.minimumIncrement(500.0);

        // Rule 2: Lambda checking bidder budget
        BidValidator budgetCapRule = (currentBid, newBid, bidder) ->
                bidder != null && newBid <= bidder.getMaxBudget();

        // Rule 3: Lambda checking verified bidder status (prior bids > 0)
        BidValidator verifiedOnlyRule = (currentBid, newBid, bidder) ->
                bidder != null && bidder.getTotalBidsPlaced() > 0;

        // Composed Rule using default .and() method
        BidValidator premiumAuctionRule = minIncrementRule.and(budgetCapRule).and(verifiedOnlyRule);

        double currentBid = 25000.0;
        System.out.println("   Current Auction Bid: INR 25,000.00");
        System.out.println("   Valid bid (INR 26,000 by Krishna, budget 100k, verified): "
                + premiumAuctionRule.validate(currentBid, 26000.0, verifiedBidder));
        System.out.println("   Invalid bid (INR 25,200 by Krishna - below +500 increment): "
                + premiumAuctionRule.validate(currentBid, 25200.0, verifiedBidder));
        System.out.println("   Invalid bid (INR 26,000 by Aarav - unverified & over 20k budget): "
                + premiumAuctionRule.validate(currentBid, 26000.0, newBidder));
    }
}
