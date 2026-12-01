package com.auction.streams;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.DoubleSummaryStatistics;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Day 14 - Streams API & SalesAnalytics Tests")
public class SalesAnalyticsTest {

    private List<Order> createDeterministicSampleOrders() {
        LocalDate d = LocalDate.of(2026, 6, 1);
        return List.of(
                new Order("ORD-1", "CUST-A", List.of("Laptop", "Mouse"), "Electronics", 2, 50000.0, OrderStatus.DELIVERED, d),
                new Order("ORD-2", "CUST-B", List.of("Watch"), "Watches", 1, 80000.0, OrderStatus.DELIVERED, d.plusDays(1)),
                new Order("ORD-3", "CUST-A", List.of("Headphones"), "Electronics", 3, 10000.0, OrderStatus.SHIPPED, d.plusDays(2)),
                new Order("ORD-4", "CUST-C", List.of("Coin Set", "Stamp"), "Collectibles", 4, 5000.0, OrderStatus.DELIVERED, d.plusDays(3)),
                new Order("ORD-5", "CUST-D", List.of("Novel"), "Books", 2, 1000.0, OrderStatus.CANCELLED, d.plusDays(4))
        );
    }

    @Test
    @DisplayName("Stream creation via collection, Stream.of, Arrays.stream, generate, iterate")
    void testStreamCreation() {
        List<String> fromCollection = List.of("A", "B").stream().toList();
        List<Integer> fromOf = Stream.of(1, 2, 3).toList();
        int fromArrays = Arrays.stream(new int[]{10, 20, 30}).sum();
        List<String> fromGenerate = Stream.generate(() -> "OK").limit(3).toList();
        List<Integer> fromIterate = Stream.iterate(1, n -> n <= 4, n -> n + 1).toList();

        assertEquals(List.of("A", "B"), fromCollection);
        assertEquals(List.of(1, 2, 3), fromOf);
        assertEquals(60, fromArrays);
        assertEquals(List.of("OK", "OK", "OK"), fromGenerate);
        assertEquals(List.of(1, 2, 3, 4), fromIterate);
    }

    @Test
    @DisplayName("Intermediate operations: filter, map, flatMap, sorted, distinct, limit")
    void testIntermediateAndFlatMapOperations() {
        List<Order> orders = createDeterministicSampleOrders();
        List<String> electronicsProducts = SalesAnalytics.extractTopDistinctDeliveredProducts(orders, "Electronics", 5);
        assertEquals(List.of("LAPTOP", "MOUSE"), electronicsProducts);

        // With limit 1
        List<String> limited = SalesAnalytics.extractTopDistinctDeliveredProducts(orders, "Electronics", 1);
        assertEquals(List.of("LAPTOP"), limited);
    }

    @Test
    @DisplayName("Terminal operations: count, reduce, anyMatch")
    void testCountAndReduce() {
        List<Order> orders = createDeterministicSampleOrders();
        assertEquals(5L, SalesAnalytics.totalOrderCount(orders));

        double reducedSum = orders.stream()
                .map(Order::getOrderTotal)
                .reduce(0.0, Double::sum);
        // 100000 + 80000 + 30000 + 20000 + 2000 = 232000
        assertEquals(232000.0, reducedSum, 0.001);
        assertTrue(orders.stream().anyMatch(o -> o.getStatus() == OrderStatus.CANCELLED));
    }

    @Test
    @DisplayName("Collectors groupingBy, partitioningBy, and duplicate-key handling in toMap()")
    void testGroupingPartitioningAndToMapMerge() {
        List<Order> orders = createDeterministicSampleOrders();

        Map<String, Double> revMap = SalesAnalytics.collectRevenueMapHandlingDuplicates(orders);
        assertEquals(130000.0, revMap.get("Electronics"), 0.001);
        assertEquals(80000.0, revMap.get("Watches"), 0.001);

        Map<Boolean, List<Order>> partitioned = SalesAnalytics.partitionOrdersByDeliveredStatus(orders);
        assertEquals(3, partitioned.get(true).size());
        assertEquals(2, partitioned.get(false).size());
    }

    @Test
    @DisplayName("Sales Analytics: revenue by category, top-3 customers, basket size, joined names, stats")
    void testSalesAnalyticsReportsDeterministic() {
        List<Order> orders = createDeterministicSampleOrders();

        // Revenue by category
        Map<String, Double> catRev = SalesAnalytics.revenueByCategory(orders);
        assertEquals(130000.0, catRev.get("Electronics"), 0.001);
        assertEquals(20000.0, catRev.get("Collectibles"), 0.001);

        // Top 3 customers: CUST-A (130k), CUST-B (80k), CUST-C (20k)
        List<Map.Entry<String, Double>> top3 = SalesAnalytics.topCustomersBySpending(orders, 3);
        assertEquals(3, top3.size());
        assertEquals("CUST-A", top3.get(0).getKey());
        assertEquals(130000.0, top3.get(0).getValue(), 0.001);
        assertEquals("CUST-B", top3.get(1).getKey());
        assertEquals("CUST-C", top3.get(2).getKey());

        // Average basket size: (2 + 1 + 3 + 4 + 2) / 5 = 2.4
        assertEquals(2.4, SalesAnalytics.averageBasketSize(orders), 0.001);

        // Joined distinct product names
        String joined = SalesAnalytics.joinedDistinctProductNames(orders);
        assertEquals("Coin Set, Headphones, Laptop, Mouse, Novel, Stamp, Watch", joined);

        // Revenue statistics
        DoubleSummaryStatistics stats = SalesAnalytics.revenueStatistics(orders);
        assertEquals(5L, stats.getCount());
        assertEquals(232000.0, stats.getSum(), 0.001);
        assertEquals(2000.0, stats.getMin(), 0.001);
        assertEquals(100000.0, stats.getMax(), 0.001);
        assertEquals(0, BigDecimal.valueOf(232000.0).compareTo(SalesAnalytics.exactTotalRevenueBigDecimal(orders)));
    }

    @Test
    @DisplayName("1,000-order generated dataset produces deterministic count and positive totals")
    void testThousandOrderDataset() {
        List<Order> orders = SalesAnalytics.generateRealisticOrders(1000);
        assertEquals(1000L, SalesAnalytics.totalOrderCount(orders));
        assertEquals(5, SalesAnalytics.revenueByCategory(orders).size());
        assertEquals(3, SalesAnalytics.topCustomersBySpending(orders, 3).size());
    }

    @Test
    @DisplayName("Stream laziness: zero work before terminal operation, short-circuiting, and IllegalStateException on reuse")
    void testStreamLazinessAndSingleUse() {
        SalesAnalytics.LazinessObservation obs = SalesAnalytics.observeStreamLaziness();
        assertEquals(0, obs.traceCountBeforeTerminal());
        assertTrue(obs.traceCountAfterTerminal() > 0);
        assertEquals("CAMERA", obs.firstMatch().orElse(""));
        // Short-circuited on first match "Camera" -> filter:Camera, map:Camera (2 events)
        assertEquals(List.of("filter:Camera", "map:Camera"), obs.traceEvents());
        assertTrue(obs.reuseThrewIllegalStateException());
    }

    @Test
    @DisplayName("Sequential and parallel streams produce exact equivalent results")
    void testSequentialAndParallelEquivalence() {
        SalesAnalytics.BenchmarkResult result = SalesAnalytics.runSequentialVsParallelBenchmark(50_000, 1, 2);
        assertTrue(result.resultsMatch(), "Sequential and parallel stream reductions must be equal");
        assertTrue(result.sequentialAvgNanos() > 0);
        assertTrue(result.parallelAvgNanos() > 0);
    }
}
