package com.auction.concurrency;

import com.auction.concurrency.SupplierService.SupplierQuote;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/**
 * Day 16 Main Lab: PriceAggregator.
 *
 * Fetches product prices from three simulated suppliers using:
 * - Part A: Sequential execution
 * - Part B: ExecutorService + Callable + Future
 * - Part C: CompletableFuture (supplyAsync, allOf, thenApply, thenCombine, exceptionally)
 */
public class PriceAggregator {

    public record AggregationResult(
            String mode,
            List<SupplierQuote> quotes,
            long elapsedNanos,
            String processedBestQuote,
            String combinedSummary
    ) {
        public double elapsedMillis() {
            return elapsedNanos / 1_000_000.0;
        }
    }

    private final SupplierService supplierService;

    public PriceAggregator() {
        this(new SupplierService());
    }

    public PriceAggregator(SupplierService supplierService) {
        this.supplierService = Objects.requireNonNull(supplierService, "SupplierService cannot be null");
    }

    public static void main(String[] args) {
        System.out.println("=================================================================");
        System.out.println("             DAY 16 LAB: SUPPLIER PRICE AGGREGATOR");
        System.out.println("=================================================================");

        PriceAggregator aggregator = new PriceAggregator();
        String product = "MacBook Pro M3";

        AggregationResult seq = aggregator.fetchSequential(product);
        AggregationResult exec = aggregator.fetchWithExecutorService(product);
        AggregationResult cf = aggregator.fetchWithCompletableFuture(product);

        printTimingComparison(seq, exec, cf);
        aggregator.demonstrateSupplierFailure(product);
    }

    /**
     * Part A — Sequential execution: invokes Supplier A, B, C one after another.
     */
    public AggregationResult fetchSequential(String productName) {
        System.out.println("\n--- Part A: Sequential Execution ---");
        long start = System.nanoTime();

        SupplierQuote qA = supplierService.fetchFromSupplierA(productName);
        SupplierQuote qB = supplierService.fetchFromSupplierB(productName, false);
        SupplierQuote qC = supplierService.fetchFromSupplierC(productName);

        long elapsed = System.nanoTime() - start;
        List<SupplierQuote> quotes = List.of(qA, qB, qC);
        System.out.printf("   Sequential Total Time: %.2f ms%n", elapsed / 1_000_000.0);
        return new AggregationResult("Sequential", quotes, elapsed, "", "");
    }

    /**
     * Part B — ExecutorService + Callable + Future.get().
     */
    public AggregationResult fetchWithExecutorService(String productName) {
        System.out.println("\n--- Part B: ExecutorService + Callable + Future ---");
        ExecutorService executor = Executors.newFixedThreadPool(3);
        long start = System.nanoTime();

        try {
            Callable<SupplierQuote> taskA = () -> supplierService.fetchFromSupplierA(productName);
            Callable<SupplierQuote> taskB = () -> supplierService.fetchFromSupplierB(productName, false);
            Callable<SupplierQuote> taskC = () -> supplierService.fetchFromSupplierC(productName);

            List<Future<SupplierQuote>> futures = List.of(
                    executor.submit(taskA),
                    executor.submit(taskB),
                    executor.submit(taskC)
            );

            // Future.get() blocks until each supplier task returns its quote
            SupplierQuote qA = futures.get(0).get();
            SupplierQuote qB = futures.get(1).get();
            SupplierQuote qC = futures.get(2).get();

            long elapsed = System.nanoTime() - start;
            List<SupplierQuote> quotes = List.of(qA, qB, qC);
            System.out.printf("   ExecutorService + Callable Total Time: %.2f ms%n", elapsed / 1_000_000.0);
            return new AggregationResult("ExecutorService + Callable", quotes, elapsed, "", "");

        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Price aggregation interrupted", ex);
        } catch (ExecutionException ex) {
            throw new IllegalStateException("Supplier task failed during ExecutorService run", ex.getCause());
        } finally {
            ConcurrencyConceptsDemo.shutdownExecutorSafely(executor);
        }
    }

    /**
     * Part C — CompletableFuture: supplyAsync(), allOf(), thenApply(), thenCombine().
     */
    public AggregationResult fetchWithCompletableFuture(String productName) {
        System.out.println("\n--- Part C: CompletableFuture (supplyAsync + allOf + thenApply + thenCombine) ---");
        ExecutorService pool = Executors.newFixedThreadPool(3);
        long start = System.nanoTime();

        try {
            CompletableFuture<SupplierQuote> fA =
                    CompletableFuture.supplyAsync(() -> supplierService.fetchFromSupplierA(productName), pool);
            CompletableFuture<SupplierQuote> fB =
                    CompletableFuture.supplyAsync(() -> supplierService.fetchFromSupplierB(productName, false), pool);
            CompletableFuture<SupplierQuote> fC =
                    CompletableFuture.supplyAsync(() -> supplierService.fetchFromSupplierC(productName), pool);

            // Wait until all 3 independent supplier calls finish
            CompletableFuture.allOf(fA, fB, fC).join();

            // thenApply(): add 2% platform inspection fee to Supplier B's quote for buyer checkout preview
            CompletableFuture<String> processedB = fB.thenApply(q ->
                    String.format("%s with 2%% inspection fee: INR %,.2f",
                            q.supplierName(), q.price() * 1.02));

            // thenCombine(): combine Supplier A and Supplier C quotes to compute average benchmark
            CompletableFuture<String> combinedAC = fA.thenCombine(fC, (qA, qC) ->
                    String.format("Avg(Supplier A & C): INR %,.2f", (qA.price() + qC.price()) / 2.0));

            String bestNote = processedB.join();
            String combinedNote = combinedAC.join();

            long elapsed = System.nanoTime() - start;
            List<SupplierQuote> quotes = List.of(fA.join(), fB.join(), fC.join());

            System.out.println("   thenApply() result:   " + bestNote);
            System.out.println("   thenCombine() result: " + combinedNote);
            System.out.printf("   CompletableFuture Total Time: %.2f ms%n", elapsed / 1_000_000.0);

            return new AggregationResult("CompletableFuture", quotes, elapsed, bestNote, combinedNote);
        } finally {
            ConcurrencyConceptsDemo.shutdownExecutorSafely(pool);
        }
    }

    /**
     * Separate failure scenario: Supplier B intentionally throws an exception,
     * recovered via exceptionally() while Supplier A and Supplier C succeed normally.
     */
    public List<SupplierQuote> demonstrateSupplierFailure(String productName) {
        System.out.println("\n--- Supplier Failure Scenario (exceptionally() Recovery) ---");
        ExecutorService pool = Executors.newFixedThreadPool(3);

        try {
            CompletableFuture<SupplierQuote> fA = CompletableFuture
                    .supplyAsync(() -> supplierService.fetchFromSupplierA(productName), pool)
                    .exceptionally(ex -> new SupplierQuote("Supplier A", productName, 0.0, true, ex.getMessage()));

            CompletableFuture<SupplierQuote> fB = CompletableFuture
                    .supplyAsync(() -> supplierService.fetchFromSupplierB(productName, true), pool)
                    .exceptionally(ex -> {
                        String reason = ex.getCause() != null ? ex.getCause().getMessage() : ex.getMessage();
                        return new SupplierQuote("Supplier B", productName, 0.0, true,
                                "Recovered via exceptionally(): " + reason);
                    });

            CompletableFuture<SupplierQuote> fC = CompletableFuture
                    .supplyAsync(() -> supplierService.fetchFromSupplierC(productName), pool)
                    .exceptionally(ex -> new SupplierQuote("Supplier C", productName, 0.0, true, ex.getMessage()));

            CompletableFuture.allOf(fA, fB, fC).join();

            List<SupplierQuote> results = List.of(fA.join(), fB.join(), fC.join());
            results.forEach(q -> System.out.println("   [FINAL] " + q.formattedSummary()));
            return results;
        } finally {
            ConcurrencyConceptsDemo.shutdownExecutorSafely(pool);
        }
    }

    public static void printTimingComparison(AggregationResult seq, AggregationResult exec, AggregationResult cf) {
        System.out.println("\n--- STEP 4: Timing Comparison (Actual Measured Times) ---");
        System.out.println("+------------------------------+------------------+");
        System.out.println("| Execution Method             | Total Time (ms)  |");
        System.out.println("+------------------------------+------------------+");
        System.out.printf("| %-28s | %13.2f ms |%n", seq.mode(), seq.elapsedMillis());
        System.out.printf("| %-28s | %13.2f ms |%n", exec.mode(), exec.elapsedMillis());
        System.out.printf("| %-28s | %13.2f ms |%n", cf.mode(), cf.elapsedMillis());
        System.out.println("+------------------------------+------------------+");
        System.out.println("Why concurrent is faster here: Each supplier simulates slow I/O (~1.1s-1.4s wait).");
        System.out.println("Sequential waits for all three (~3.7s total), while concurrent tasks overlap wait times (~1.4s).");
        System.out.println("Note: Actual timings depend on OS scheduling/load, and concurrency does NOT speed up tiny CPU-only tasks.");
    }
}
