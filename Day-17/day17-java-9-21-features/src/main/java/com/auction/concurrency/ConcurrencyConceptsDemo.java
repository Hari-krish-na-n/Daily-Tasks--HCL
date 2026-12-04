package com.auction.concurrency;

import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

/**
 * Day 16 Step 2: Concurrency Concepts Demonstration.
 *
 * Covers:
 * 1. Threads vs Executors (why thread pools manage threads better than raw new Thread())
 * 2. Runnable vs Callable (void + no checked exceptions vs returns V + throws Exception)
 * 3. Future & blocking Future.get()
 * 4. CompletableFuture basics: supplyAsync(), thenApply(), thenCombine(), allOf(), exceptionally()
 */
public class ConcurrencyConceptsDemo {

    public static void main(String[] args) {
        System.out.println("=================================================================");
        System.out.println("          DAY 16: CONCURRENCY ESSENTIALS - CONCEPTS DEMO");
        System.out.println("=================================================================");

        demonstrateThreadsVsExecutors();
        demonstrateCallableVsRunnableAndFuture();
        demonstrateCompletableFutureBasics();
    }

    /**
     * 1. Threads vs Executors:
     * Creating a Thread directly starts one OS thread per task and throws it away afterward.
     * ExecutorService uses a reusable thread pool, bounding concurrency and lowering overhead.
     */
    public static void demonstrateThreadsVsExecutors() {
        System.out.println("\n--- 1. Threads vs Executors ---");

        // Direct Thread creation
        Thread rawThread = new Thread(() ->
                System.out.println("   [Direct Thread] Running on: " + Thread.currentThread().getName()),
                "auction-worker-raw");
        rawThread.start();
        try {
            rawThread.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("   [Direct Thread] Interrupted while waiting for thread join.");
        }

        // ExecutorService with fixed thread pool (reuses 2 worker threads for 3 tasks)
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            for (int i = 1; i <= 3; i++) {
                final int taskNumber = i;
                executor.submit(() -> System.out.println(
                        "   [ExecutorService Pool] Task #" + taskNumber
                                + " executed by: " + Thread.currentThread().getName()));
            }
        } finally {
            shutdownExecutorSafely(executor);
        }
        System.out.println("   Why thread pools? They reuse threads, avoid unbounded thread creation, and queue excess tasks safely.");
    }

    /**
     * 2 & 3. Runnable vs Callable and Future.get() blocking behavior.
     */
    public static void demonstrateCallableVsRunnableAndFuture() {
        System.out.println("\n--- 2 & 3. Runnable vs Callable and Future.get() ---");

        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            // Runnable: no return value (void), cannot throw checked exceptions
            Runnable logTask = () -> System.out.println("   [Runnable] Logging auction heartbeat (returns void).");
            executor.submit(logTask);

            // Callable<String>: returns a result and may throw checked exceptions
            Callable<String> priceCheckTask = () -> {
                Thread.sleep(300);
                return "INR 142,500.00 (Verified Market Benchmark)";
            };

            Future<String> future = executor.submit(priceCheckTask);
            System.out.println("   [Future] Task submitted. isDone() immediately after submit: " + future.isDone());
            System.out.println("   [Future] Calling future.get() -> main thread blocks until result is ready...");

            // Future.get() blocks the calling thread until the Callable completes
            String result = future.get();
            System.out.println("   [Future] isDone() after get(): " + future.isDone() + " | Result = " + result);

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("   [Future] Interrupted while waiting for Callable result.");
        } catch (ExecutionException e) {
            System.out.println("   [Future] Callable threw an exception: " + e.getCause().getMessage());
        } finally {
            shutdownExecutorSafely(executor);
        }
    }

    /**
     * 4. CompletableFuture basics: supplyAsync(), thenApply(), thenCombine(), allOf(), exceptionally().
     */
    public static void demonstrateCompletableFutureBasics() {
        System.out.println("\n--- 4. CompletableFuture Basics ---");

        // supplyAsync(): runs a Supplier asynchronously and returns CompletableFuture<T>
        CompletableFuture<Double> basePriceFuture = CompletableFuture.supplyAsync(() -> 10000.0);

        // thenApply(): transforms the result synchronously/chained once available (like Stream.map)
        CompletableFuture<Double> taxedPriceFuture = basePriceFuture.thenApply(price -> price * 1.18);
        System.out.printf("   supplyAsync() + thenApply() (18%% GST): INR %,.2f%n", taxedPriceFuture.join());

        // thenCombine(): merges results from TWO independent CompletableFutures when both finish
        CompletableFuture<Double> shippingFeeFuture = CompletableFuture.supplyAsync(() -> 250.0);
        CompletableFuture<Double> finalTotalFuture = taxedPriceFuture.thenCombine(
                shippingFeeFuture,
                (taxedPrice, shipping) -> taxedPrice + shipping
        );
        System.out.printf("   thenCombine() (taxed price + shipping): INR %,.2f%n", finalTotalFuture.join());

        // allOf(): waits until multiple independent CompletableFutures have all completed
        CompletableFuture<String> checkSeller = CompletableFuture.supplyAsync(() -> "SellerVerified");
        CompletableFuture<String> checkStock = CompletableFuture.supplyAsync(() -> "InStock");
        CompletableFuture<Void> allDone = CompletableFuture.allOf(checkSeller, checkStock);
        allDone.join();
        System.out.println("   allOf() completed: " + checkSeller.join() + " & " + checkStock.join());

        // exceptionally(): recovers gracefully from an exception inside the async stage
        CompletableFuture<String> failingFuture = CompletableFuture.<String>supplyAsync(() -> {
            throw new IllegalStateException("External pricing service timed out");
        }).exceptionally(ex -> "Fallback Price (Recovered from: " + ex.getMessage() + ")");
        System.out.println("   exceptionally() recovery: " + failingFuture.join());
    }

    /**
     * Reusable helper to cleanly shut down any ExecutorService.
     */
    public static void shutdownExecutorSafely(ExecutorService executor) {
        executor.shutdown();
        try {
            if (!executor.awaitTermination(5, TimeUnit.SECONDS)) {
                executor.shutdownNow();
            }
        } catch (InterruptedException e) {
            executor.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
}
