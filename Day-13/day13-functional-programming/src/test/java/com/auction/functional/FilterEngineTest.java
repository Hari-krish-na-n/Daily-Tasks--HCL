package com.auction.functional;

import com.auction.model.Bidder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Day 13 - FilterEngine and Functional Programming Tests")
public class FilterEngineTest {

    private List<Product> catalog;

    @BeforeEach
    void setUp() {
        catalog = FilterEngine.createSampleCatalog();
    }

    @Test
    @DisplayName("Predicate filtering by price range, category, and stock")
    void testIndividualPredicates() {
        List<Product> inStock = FilterEngine.filterProducts(catalog, FilterEngine.isInStock());
        assertEquals(6, inStock.size());

        List<Product> electronics = FilterEngine.filterProducts(catalog, FilterEngine.hasCategory("Electronics"));
        assertEquals(4, electronics.size());

        List<Product> affordable = FilterEngine.filterProducts(catalog, FilterEngine.priceBetween(5000.0, 25000.0));
        assertEquals(4, affordable.size());
    }

    @Test
    @DisplayName("Predicate composition using and(), or(), and negate()")
    void testPredicateComposition() {
        Predicate<Product> inStock = FilterEngine.isInStock();
        Predicate<Product> electronics = FilterEngine.hasCategory("Electronics");
        Predicate<Product> collectibles = FilterEngine.hasCategory("Collectibles");
        Predicate<Product> midRange = FilterEngine.priceBetween(10000.0, 150000.0);

        // and()
        List<Product> inStockMidElectronics = FilterEngine.filterProducts(
                catalog, inStock.and(electronics).and(midRange));
        assertEquals(2, inStockMidElectronics.size()); // MacBook Pro M3, Sony WH-1000XM5

        // or() + and()
        List<Product> elecOrCollInStock = FilterEngine.filterProducts(
                catalog, electronics.or(collectibles).and(inStock));
        assertEquals(6, elecOrCollInStock.size());

        // negate()
        List<Product> outOfStock = FilterEngine.filterProducts(catalog, inStock.negate());
        assertEquals(2, outOfStock.size()); // Rolex, Canon EOS R6
    }

    @Test
    @DisplayName("Function composition using andThen() and compose()")
    void testFunctionComposition() {
        Product macbook = catalog.get(0); // 145000.0

        Function<Product, String> discountChain = FilterEngine.buildDiscountedDescriptionChain(10.0);
        String discounted = discountChain.apply(macbook);
        assertTrue(discounted.contains("130,500.00"));

        Function<Double, String> gstComposeChain = FilterEngine.buildTaxedPriceFormatterCompose(18.0);
        String taxed = gstComposeChain.apply(1000.0);
        assertTrue(taxed.contains("1,180.00"));

        // Verify compose vs andThen order explicitly
        Function<Integer, Integer> addTwo = x -> x + 2;
        Function<Integer, Integer> timesThree = x -> x * 3;
        assertEquals(12, addTwo.andThen(timesThree).apply(2)); // (2 + 2) * 3 = 12
        assertEquals(8, addTwo.compose(timesThree).apply(2));  // (2 * 3) + 2 = 8
    }

    @Test
    @DisplayName("Supplier default value creation and Consumer processing")
    void testSupplierAndConsumer() {
        Supplier<Product> supplier = FilterEngine.createDefaultProductSupplier();
        Product defaultProduct = supplier.get();
        assertNotNull(defaultProduct);
        assertEquals("Default Sample Product", defaultProduct.getName());
        assertTrue(defaultProduct.isInStock());

        List<String> collectedNames = new ArrayList<>();
        Consumer<Product> collector = p -> collectedNames.add(p.getName());
        catalog.subList(0, 3).forEach(collector);
        assertEquals(List.of("MacBook Pro M3", "Sony WH-1000XM5", "Vintage Rolex Submariner"), collectedNames);
    }

    @Test
    @DisplayName("Custom @FunctionalInterface BidValidator validates valid, invalid, and composed rules")
    void testCustomFunctionalInterfaceBidValidator() {
        Bidder verified = new Bidder(1, "krishna", "pass", "Krishna", "k@auction.com", 50000.0);
        verified.incrementBidCount();

        Bidder unverified = new Bidder(2, "newbie", "pass", "Newbie", "n@auction.com", 20000.0);

        BidValidator minIncrement = BidValidator.minimumIncrement(500.0);
        BidValidator budgetCheck = (curr, next, b) -> b != null && next <= b.getMaxBudget();
        BidValidator verifiedOnly = (curr, next, b) -> b != null && b.getTotalBidsPlaced() > 0;

        BidValidator combined = minIncrement.and(budgetCheck).and(verifiedOnly);

        assertTrue(combined.validate(10000.0, 10500.0, verified));
        assertFalse(combined.validate(10000.0, 10200.0, verified)); // fails min increment
        assertFalse(combined.validate(10000.0, 10500.0, unverified)); // fails verified check
        assertFalse(combined.validate(10000.0, 60000.0, verified)); // fails budget check
    }

    @Test
    @DisplayName("All four Method Reference types execute accurately")
    void testAllFourMethodReferenceTypes() {
        Product sample = new Product(102, "Sony WH-1000XM5", "Electronics", 24000.0, true);

        // 1. Static method reference
        Function<Product, String> staticRef = FilterEngine::formatProductLine;
        assertTrue(staticRef.apply(sample).contains("Sony WH-1000XM5"));

        // 2. Bound instance method reference
        FilterEngine.CurrencyFormatter formatter = new FilterEngine.CurrencyFormatter("INR");
        Function<Double, String> boundRef = formatter::format;
        assertEquals("INR 24,000.00", boundRef.apply(24000.0));

        // 3. Arbitrary instance method reference
        Function<Product, String> arbitraryRef = Product::getName;
        assertEquals("Sony WH-1000XM5", arbitraryRef.apply(sample));

        // 4. Constructor reference
        Supplier<Product> noArgCtor = Product::new;
        FilterEngine.ProductFactory fiveArgCtor = Product::new;
        assertEquals(0, noArgCtor.get().getProductId());
        Product created = fiveArgCtor.create(99, "Desk Lamp", "Home", 1500.0, true);
        assertEquals(99, created.getProductId());
        assertEquals("Desk Lamp", created.getName());
    }

    @Test
    @DisplayName("Lambda comparator produces deterministic price-ascending sort")
    void testLambdaComparatorReplacesAnonymousClass() {
        List<Product> sorted = new ArrayList<>(catalog);
        sorted.sort(Comparator.comparingDouble(Product::getPrice));

        assertEquals("Antique Brass Compass", sorted.get(0).getName());
        assertEquals("Vintage Rolex Submariner", sorted.get(sorted.size() - 1).getName());
    }
}
