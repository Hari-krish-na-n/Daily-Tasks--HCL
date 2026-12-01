package com.auction.streams;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.DoubleSummaryStatistics;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * Day 14 Main Practice File: Java Streams API & Sales Analytics.
 *
 * Covers:
 * A. Stream Creation (collection.stream, Stream.of, Arrays.stream, Stream.generate, Stream.iterate)
 * B. Intermediate Operations (filter, map, flatMap, sorted, distinct, limit)
 * C. Terminal Operations (collect, reduce, count, anyMatch)
 * D. Collectors API (groupingBy, partitioningBy, toMap with merge, joining,
 *    summarizingDouble, summingDouble, averagingDouble)
 * E. Sales Analytics Exercise over 1,000 realistic orders
 * F. Stream Laziness & Single-Use Consumption
 * G. Sequential vs Parallel Streams CPU-bound benchmark
 */
public class SalesAnalytics {

    public record BenchmarkResult(
            int elementCount,
            long sequentialResult,
            long parallelResult,
            long sequentialAvgNanos,
            long parallelAvgNanos
    ) {
        public boolean resultsMatch() {
            return sequentialResult == parallelResult;
        }
    }

    public static void main(String[] args) {
        System.out.println("=================================================================");
        System.out.println("         DAY 14: JAVA STREAMS API & SALES ANALYTICS");
        System.out.println("=================================================================");

        List<Order> sampleOrders = generateRealisticOrders(1000);

        demonstrateStreamCreation();
        demonstrateIntermediateOperations(sampleOrders);
        demonstrateTerminalOperations(sampleOrders);
        demonstrateCollectorsApi(sampleOrders);
        runSalesAnalyticsReports(sampleOrders);
        demonstrateStreamLaziness();

        BenchmarkResult bench = runSequentialVsParallelBenchmark(400_000, 2, 3);
        printBenchmarkResult(bench);

        System.out.println("\n--- SalesAnalytics Demonstration Complete ---");
    }

    // =========================================================================
    // DETERMINISTIC 1,000-ORDER DATASET GENERATOR
    // =========================================================================

    /**
     * Generates a deterministic dataset of realistic auction/ecommerce orders.
     * Using deterministic index math guarantees reproducible results across runs and tests.
     */
    public static List<Order> generateRealisticOrders(int count) {
        String[] categories = {"Electronics", "Collectibles", "Watches", "Home", "Books"};
        String[][] categoryProducts = {
                {"MacBook Pro M3", "Sony WH-1000XM5", "Mechanical Keyboard", "4K OLED Monitor"},
                {"1965 Silver Coin Set", "Signed Cricket Bat", "Antique Brass Compass", "Vintage Stamp Album"},
                {"Seiko Presage Watch", "Rolex Submariner", "Casio G-Shock Limited", "Omega Seamaster"},
                {"Espresso Machine", "Dyson Air Purifier", "Smart LED Lamp", "Ceramic Tea Set"},
                {"Effective Java", "Clean Architecture", "Java Concurrency in Practice", "Designing Data-Intensive Apps"}
        };
        double[][] categoryPrices = {
                {145000.0, 24000.0, 8500.0, 42000.0},
                {15000.0, 42000.0, 6500.0, 9500.0},
                {35000.0, 320000.0, 14000.0, 210000.0},
                {28000.0, 34000.0, 3500.0, 4800.0},
                {1200.0, 1100.0, 1400.0, 1800.0}
        };
        OrderStatus[] statuses = {
                OrderStatus.DELIVERED, OrderStatus.DELIVERED, OrderStatus.SHIPPED,
                OrderStatus.PENDING, OrderStatus.CANCELLED
        };

        LocalDate baseDate = LocalDate.of(2026, 1, 1);
        List<Order> orders = new ArrayList<>(count);

        for (int i = 0; i < count; i++) {
            int catIdx = i % categories.length;
            int prodIdx = (i / categories.length) % categoryProducts[catIdx].length;
            int secondProdIdx = (prodIdx + 1) % categoryProducts[catIdx].length;

            List<String> items = (i % 3 == 0)
                    ? List.of(categoryProducts[catIdx][prodIdx], categoryProducts[catIdx][secondProdIdx])
                    : List.of(categoryProducts[catIdx][prodIdx]);

            // Skew customer spending deterministically so top 3 customers stand out cleanly
            int customerNum = (i < 90 && i % 3 == 0) ? (i % 3) + 1 : ((i * 7) % 50) + 1;
            String customerId = String.format("CUST-%03d", customerNum);

            int quantity = (i % 4) + 1;
            double unitPrice = categoryPrices[catIdx][prodIdx];
            OrderStatus status = statuses[i % statuses.length];
            LocalDate orderDate = baseDate.plusDays(i % 300);

            orders.add(new Order(
                    String.format("ORD-%04d", 1001 + i),
                    customerId,
                    items,
                    categories[catIdx],
                    quantity,
                    unitPrice,
                    status,
                    orderDate
            ));
        }
        return orders;
    }

    // =========================================================================
    // A. STREAM CREATION
    // =========================================================================

    public static void demonstrateStreamCreation() {
        System.out.println("\n--- A. Stream Creation ---");
        System.out.println("   Note: Intermediate operations (filter, map) return a new Stream lazily.");
        System.out.println("   Terminal operations (collect, count, forEach) trigger execution and produce a result.");

        // 1. collection.stream()
        List<String> roles = List.of("ADMIN", "SELLER", "BIDDER");
        List<String> lowerRoles = roles.stream().map(String::toLowerCase).toList();
        System.out.println("   1. collection.stream(): " + lowerRoles);

        // 2. Stream.of()
        List<String> categories = Stream.of("Electronics", "Watches", "Collectibles").sorted().toList();
        System.out.println("   2. Stream.of():         " + categories);

        // 3. Arrays.stream()
        double[] sampleBids = {10000.0, 12500.0, 15000.0, 18500.0};
        double bidArraySum = Arrays.stream(sampleBids).sum();
        System.out.printf("   3. Arrays.stream():     Sum = INR %,.2f%n", bidArraySum);

        // 4. Stream.generate() (infinite stream bounded by limit)
        AtomicInteger ticketSeq = new AtomicInteger(100);
        List<String> generatedTickets = Stream.generate(() -> "TKT-" + ticketSeq.incrementAndGet())
                .limit(3)
                .toList();
        System.out.println("   4. Stream.generate():   " + generatedTickets);

        // 5. Stream.iterate() (finite seeded sequence)
        List<Integer> bidLadder = Stream.iterate(5000, amount -> amount <= 8000, amount -> amount + 1000)
                .toList();
        System.out.println("   5. Stream.iterate():    Bid ladder = " + bidLadder);
    }

    // =========================================================================
    // B. INTERMEDIATE OPERATIONS
    // =========================================================================

    public static List<String> extractTopDistinctDeliveredProducts(List<Order> orders, String category, int limit) {
        return orders.stream()
                .filter(Order::isDelivered)
                .filter(o -> o.getCategory().equalsIgnoreCase(category))
                .flatMap(o -> o.getProducts().stream())
                .map(String::toUpperCase)
                .distinct()
                .sorted()
                .limit(limit)
                .toList();
    }

    public static void demonstrateIntermediateOperations(List<Order> orders) {
        System.out.println("\n--- B. Intermediate Operations (filter, map, flatMap, sorted, distinct, limit) ---");
        List<String> electronicsProducts = extractTopDistinctDeliveredProducts(orders, "Electronics", 5);
        System.out.println("   Top distinct DELIVERED Electronics products (uppercase, sorted, limit 5):");
        electronicsProducts.forEach(p -> System.out.println("   - " + p));
    }

    // =========================================================================
    // C. TERMINAL OPERATIONS
    // =========================================================================

    public static void demonstrateTerminalOperations(List<Order> orders) {
        System.out.println("\n--- C. Terminal Operations (collect, reduce, count, anyMatch) ---");
        System.out.println("   A stream pipeline remains dormant until a terminal operation is invoked.");

        // 1. collect()
        List<String> highValueOrderIds = orders.stream()
                .filter(o -> o.getOrderTotal() >= 500_000.0)
                .limit(3)
                .map(Order::getOrderId)
                .collect(Collectors.toList());
        System.out.println("   1. collect() sample high-value order IDs: " + highValueOrderIds);

        // 2. reduce()
        double totalDeliveredRevenue = orders.stream()
                .filter(Order::isDelivered)
                .map(Order::getOrderTotal)
                .reduce(0.0, Double::sum);
        System.out.printf("   2. reduce() total DELIVERED revenue: INR %,.2f%n", totalDeliveredRevenue);

        // 3. count()
        long cancelledCount = orders.stream()
                .filter(o -> o.getStatus() == OrderStatus.CANCELLED)
                .count();
        System.out.println("   3. count() CANCELLED orders: " + cancelledCount);

        // 4. anyMatch()
        boolean hasMegaOrder = orders.stream().anyMatch(o -> o.getOrderTotal() >= 1_000_000.0);
        System.out.println("   4. anyMatch() order >= INR 1,000,000: " + hasMegaOrder);
    }

    // =========================================================================
    // D. COLLECTORS API (ALL 7 COLLECTORS)
    // =========================================================================

    public static Map<String, Double> collectRevenueMapHandlingDuplicates(List<Order> orders) {
        // Demonstrates Collectors.toMap with a merge function (Double::sum) for duplicate category keys
        return orders.stream()
                .collect(Collectors.toMap(
                        Order::getCategory,
                        Order::getOrderTotal,
                        Double::sum,
                        TreeMap::new
                ));
    }

    public static void demonstrateCollectorsApi(List<Order> orders) {
        System.out.println("\n--- D. Collectors API Showcase ---");

        // 1. groupingBy()
        Map<OrderStatus, Long> countByStatus = orders.stream()
                .collect(Collectors.groupingBy(Order::getStatus, Collectors.counting()));
        System.out.println("   1. groupingBy(status, counting): " + countByStatus);

        // 2. partitioningBy()
        Map<Boolean, Long> deliveredPartitionCounts = orders.stream()
                .collect(Collectors.partitioningBy(Order::isDelivered, Collectors.counting()));
        System.out.println("   2. partitioningBy(isDelivered):  " + deliveredPartitionCounts);

        // 3. toMap() with duplicate key merge function
        Map<String, Double> toMapRevenue = collectRevenueMapHandlingDuplicates(orders);
        System.out.println("   3. toMap() with Double::sum merge: " + toMapRevenue.keySet());

        // 4. joining()
        String sampleCategoriesJoined = orders.stream()
                .map(Order::getCategory)
                .distinct()
                .sorted()
                .collect(Collectors.joining(" | "));
        System.out.println("   4. joining(): " + sampleCategoriesJoined);

        // 5. summarizingDouble()
        DoubleSummaryStatistics stats = orders.stream()
                .collect(Collectors.summarizingDouble(Order::getOrderTotal));
        System.out.printf("   5. summarizingDouble(): count=%d, min=INR %,.2f, max=INR %,.2f%n",
                stats.getCount(), stats.getMin(), stats.getMax());

        // 6. summingDouble()
        double totalRevenue = orders.stream().collect(Collectors.summingDouble(Order::getOrderTotal));
        System.out.printf("   6. summingDouble(): Total = INR %,.2f%n", totalRevenue);

        // 7. averagingDouble()
        double avgQty = orders.stream().collect(Collectors.averagingDouble(Order::getQuantity));
        System.out.printf("   7. averagingDouble(): Avg Quantity = %.2f units%n", avgQty);
    }

    // =========================================================================
    // E. SALES ANALYTICS EXERCISE (1,000 ORDERS)
    // =========================================================================

    /** 1. Total revenue by product category using groupingBy() + summingDouble(). */
    public static Map<String, Double> revenueByCategory(List<Order> orders) {
        return orders.stream()
                .collect(Collectors.groupingBy(
                        Order::getCategory,
                        TreeMap::new,
                        Collectors.summingDouble(Order::getOrderTotal)
                ));
    }

    /** 2. Top N customers by total spending. */
    public static List<Map.Entry<String, Double>> topCustomersBySpending(List<Order> orders, int topN) {
        return orders.stream()
                .collect(Collectors.groupingBy(
                        Order::getCustomerId,
                        Collectors.summingDouble(Order::getOrderTotal)
                ))
                .entrySet()
                .stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed()
                        .thenComparing(Map.Entry.comparingByKey()))
                .limit(topN)
                .toList();
    }

    /** 3. Orders partitioned by delivery completion status using partitioningBy(). */
    public static Map<Boolean, List<Order>> partitionOrdersByDeliveredStatus(List<Order> orders) {
        return orders.stream()
                .collect(Collectors.partitioningBy(Order::isDelivered));
    }

    /** 4. Average basket size (average item quantity per order) using averagingDouble(). */
    public static double averageBasketSize(List<Order> orders) {
        return orders.stream()
                .collect(Collectors.averagingDouble(Order::getQuantity));
    }

    /** 5. Comma-joined distinct product names using joining(). */
    public static String joinedDistinctProductNames(List<Order> orders) {
        return orders.stream()
                .flatMap(order -> order.getProducts().stream())
                .distinct()
                .sorted()
                .collect(Collectors.joining(", "));
    }

    /** 6. Revenue statistics using summarizingDouble(). */
    public static DoubleSummaryStatistics revenueStatistics(List<Order> orders) {
        return orders.stream()
                .collect(Collectors.summarizingDouble(Order::getOrderTotal));
    }

    /** 7. Total number of orders using count(). */
    public static long totalOrderCount(List<Order> orders) {
        return orders.stream().count();
    }

    /** Exact BigDecimal sum for comparison against double floating-point summation. */
    public static BigDecimal exactTotalRevenueBigDecimal(List<Order> orders) {
        return orders.stream()
                .map(o -> BigDecimal.valueOf(o.getUnitPrice()).multiply(BigDecimal.valueOf(o.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public static void runSalesAnalyticsReports(List<Order> orders) {
        System.out.println("\n--- E. Sales Analytics Reports (Dataset: " + orders.size() + " Orders) ---");

        System.out.println("   1. Total Revenue by Category:");
        revenueByCategory(orders).forEach((cat, rev) ->
                System.out.printf("      - %-14s : INR %,.2f%n", cat, rev));

        System.out.println("   2. Top 3 Customers by Total Spending:");
        List<Map.Entry<String, Double>> top3 = topCustomersBySpending(orders, 3);
        for (int i = 0; i < top3.size(); i++) {
            System.out.printf("      #%d %-10s : INR %,.2f%n",
                    i + 1, top3.get(i).getKey(), top3.get(i).getValue());
        }

        Map<Boolean, List<Order>> partitioned = partitionOrdersByDeliveredStatus(orders);
        System.out.printf("   3. Orders Partitioned by Delivered Status: Delivered=%d, Non-Delivered=%d%n",
                partitioned.get(true).size(), partitioned.get(false).size());

        System.out.printf("   4. Average Basket Size: %.2f units/order%n", averageBasketSize(orders));
        System.out.println("   5. Comma-Joined Distinct Products: " + joinedDistinctProductNames(orders));

        DoubleSummaryStatistics stats = revenueStatistics(orders);
        System.out.printf("   6. Revenue Statistics: Count=%d | Sum=INR %,.2f | Avg=INR %,.2f | Min=INR %,.2f | Max=INR %,.2f%n",
                stats.getCount(), stats.getSum(), stats.getAverage(), stats.getMin(), stats.getMax());
        System.out.printf("      (Note: double vs BigDecimal check -> BigDecimal Sum = INR %,.2f; use BigDecimal in production billing to avoid binary floating-point rounding)%n",
                exactTotalRevenueBigDecimal(orders));

        System.out.println("   7. Total Orders (count()): " + totalOrderCount(orders));
    }

    // =========================================================================
    // F. STREAM LAZINESS & SINGLE-USE CONSUMPTION
    // =========================================================================

    public record LazinessObservation(
            int traceCountBeforeTerminal,
            int traceCountAfterTerminal,
            Optional<String> firstMatch,
            boolean reuseThrewIllegalStateException,
            List<String> traceEvents
    ) {}

    public static LazinessObservation observeStreamLaziness() {
        List<String> trace = new ArrayList<>();
        List<String> items = List.of("Camera", "Laptop", "Watch", "Keyboard");

        Stream<String> lazyPipeline = items.stream()
                .filter(name -> {
                    trace.add("filter:" + name);
                    return name.length() >= 6;
                })
                .map(name -> {
                    trace.add("map:" + name);
                    return name.toUpperCase();
                });

        int beforeCount = trace.size(); // Should be 0! No work performed yet.

        Optional<String> first = lazyPipeline.findFirst(); // Terminal operation triggers execution
        int afterCount = trace.size();

        boolean reuseFailed = false;
        try {
            // Attempting to reuse a consumed stream throws IllegalStateException
            lazyPipeline.count();
        } catch (IllegalStateException ex) {
            reuseFailed = true;
        }

        return new LazinessObservation(beforeCount, afterCount, first, reuseFailed, List.copyOf(trace));
    }

    public static void demonstrateStreamLaziness() {
        System.out.println("\n--- F. Stream Laziness & Consumption ---");
        LazinessObservation obs = observeStreamLaziness();
        System.out.println("   Trace operations executed BEFORE terminal op: " + obs.traceCountBeforeTerminal());
        System.out.println("   Trace operations executed AFTER findFirst(): " + obs.traceCountAfterTerminal()
                + " -> " + obs.traceEvents());
        System.out.println("   First match: " + obs.firstMatch().orElse("none"));
        System.out.println("   Reusing consumed stream threw IllegalStateException? " + obs.reuseThrewIllegalStateException());
    }

    // =========================================================================
    // G. SEQUENTIAL VS PARALLEL STREAMS
    // =========================================================================

    /**
     * Deterministic CPU-bound computation per element using integer arithmetic
     * so sequential and parallel reductions produce exact identical results.
     */
    public static long cpuHeavyTransform(int value) {
        long acc = value;
        for (int i = 1; i <= 80; i++) {
            acc = (acc * 31 + i) % 1_000_000_007L;
        }
        return acc;
    }

    public static BenchmarkResult runSequentialVsParallelBenchmark(int size, int warmupRounds, int measuredRounds) {
        List<Integer> data = IntStream.rangeClosed(1, size).boxed().toList();

        // Warm-up JIT compiler
        for (int w = 0; w < warmupRounds; w++) {
            data.stream().mapToLong(SalesAnalytics::cpuHeavyTransform).sum();
            data.parallelStream().mapToLong(SalesAnalytics::cpuHeavyTransform).sum();
        }

        long seqTotalNanos = 0;
        long parTotalNanos = 0;
        long seqResult = 0;
        long parResult = 0;

        for (int r = 0; r < measuredRounds; r++) {
            long t1 = System.nanoTime();
            seqResult = data.stream().mapToLong(SalesAnalytics::cpuHeavyTransform).sum();
            long t2 = System.nanoTime();
            seqTotalNanos += (t2 - t1);

            long t3 = System.nanoTime();
            parResult = data.parallelStream().mapToLong(SalesAnalytics::cpuHeavyTransform).sum();
            long t4 = System.nanoTime();
            parTotalNanos += (t4 - t3);
        }

        return new BenchmarkResult(
                size,
                seqResult,
                parResult,
                seqTotalNanos / measuredRounds,
                parTotalNanos / measuredRounds
        );
    }

    private static void printBenchmarkResult(BenchmarkResult result) {
        System.out.println("\n--- G. Sequential vs Parallel Streams (CPU-Bound Benchmark) ---");
        System.out.println("   Dataset size: " + result.elementCount() + " elements | Available CPU cores: "
                + Runtime.getRuntime().availableProcessors());
        System.out.printf("   Sequential average time: %.2f ms (result=%d)%n",
                result.sequentialAvgNanos() / 1_000_000.0, result.sequentialResult());
        System.out.printf("   Parallel   average time: %.2f ms (result=%d)%n",
                result.parallelAvgNanos() / 1_000_000.0, result.parallelResult());
        System.out.println("   Results equivalent? " + result.resultsMatch());
        System.out.println("   Takeaway: Parallel streams help on large, stateless CPU-bound workloads across multiple cores,");
        System.out.println("   but can hurt performance on small datasets, I/O-bound tasks, or shared-state contention due to");
        System.out.println("   ForkJoinPool splitting/merging overhead.");
    }
}
