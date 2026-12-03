package com.auction.concurrency;

import com.auction.concurrency.SupplierService.SupplierQuote;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Day 16 - Concurrency Essentials & PriceAggregator Tests")
public class PriceAggregatorTest {

    @Test
    @DisplayName("Sequential, ExecutorService+Callable, and CompletableFuture return all three supplier quotes")
    void testAllThreeExecutionModesReturnEquivalentQuotes() {
        SupplierService fastSuppliers = new SupplierService(60L, 90L, 70L);
        PriceAggregator aggregator = new PriceAggregator(fastSuppliers);

        PriceAggregator.AggregationResult seq = aggregator.fetchSequential("MacBook Pro M3");
        PriceAggregator.AggregationResult exec = aggregator.fetchWithExecutorService("MacBook Pro M3");
        PriceAggregator.AggregationResult cf = aggregator.fetchWithCompletableFuture("MacBook Pro M3");

        assertEquals(3, seq.quotes().size());
        assertEquals(3, exec.quotes().size());
        assertEquals(3, cf.quotes().size());

        assertEquals(138500.0, seq.quotes().get(0).price());
        assertEquals(134900.0, exec.quotes().get(1).price());
        assertEquals(141200.0, cf.quotes().get(2).price());

        assertTrue(seq.elapsedNanos() > 0);
        assertTrue(exec.elapsedNanos() > 0);
        assertTrue(cf.elapsedNanos() > 0);

        // Verify thenApply() and thenCombine() outputs
        assertTrue(cf.processedBestQuote().contains("Supplier B"));
        assertTrue(cf.combinedSummary().contains("Avg(Supplier A & C)"));
    }

    @Test
    @DisplayName("Future.get() blocks until Callable completes and executor shuts down cleanly")
    void testFutureBlockingAndExecutorShutdown() throws Exception {
        SupplierService service = new SupplierService(150L, 50L, 50L);
        ExecutorService executor = Executors.newFixedThreadPool(1);

        try {
            Future<SupplierQuote> future = executor.submit(() -> service.fetchFromSupplierA("Camera"));
            assertFalse(future.isDone(), "Future should not be completed immediately for 150ms task");

            SupplierQuote quote = future.get(); // blocks until complete
            assertTrue(future.isDone());
            assertEquals("Supplier A", quote.supplierName());
            assertEquals(138500.0, quote.price());
        } finally {
            ConcurrencyConceptsDemo.shutdownExecutorSafely(executor);
        }

        assertTrue(executor.isShutdown());
        assertTrue(executor.isTerminated());
    }

    @Test
    @DisplayName("exceptionally() recovers from simulated supplier failure while other suppliers complete")
    void testSupplierFailureRecoveryWithExceptionally() {
        SupplierService fastSuppliers = new SupplierService(40L, 40L, 40L);
        PriceAggregator aggregator = new PriceAggregator(fastSuppliers);

        List<SupplierQuote> results = aggregator.demonstrateSupplierFailure("MacBook Pro M3");
        assertEquals(3, results.size());

        SupplierQuote quoteA = results.get(0);
        SupplierQuote quoteB = results.get(1);
        SupplierQuote quoteC = results.get(2);

        assertFalse(quoteA.fallback());
        assertEquals(138500.0, quoteA.price());

        assertTrue(quoteB.fallback());
        assertEquals(0.0, quoteB.price());
        assertTrue(quoteB.note().contains("Recovered via exceptionally()"));

        assertFalse(quoteC.fallback());
        assertEquals(141200.0, quoteC.price());
    }

    @Test
    @DisplayName("Interrupted supplier task restores thread interrupt flag")
    void testInterruptionRestoresInterruptStatus() throws InterruptedException {
        SupplierService slowSupplier = new SupplierService(2000L, 50L, 50L);
        AtomicBoolean interruptPreserved = new AtomicBoolean(false);
        AtomicBoolean threwExpected = new AtomicBoolean(false);

        Thread worker = new Thread(() -> {
            try {
                slowSupplier.fetchFromSupplierA("Laptop");
            } catch (IllegalStateException ex) {
                threwExpected.set(true);
                interruptPreserved.set(Thread.currentThread().isInterrupted());
            }
        });

        worker.start();
        Thread.sleep(60L);
        worker.interrupt();
        worker.join(2000L);

        assertTrue(threwExpected.get());
        assertTrue(interruptPreserved.get(), "InterruptedException handler must restore interrupt status");
    }

    @Test
    @DisplayName("CompletableFuture allOf, thenApply, and thenCombine compose results accurately")
    void testCompletableFutureOperators() {
        CompletableFuture<Integer> a = CompletableFuture.supplyAsync(() -> 100);
        CompletableFuture<Integer> b = CompletableFuture.supplyAsync(() -> 50);

        CompletableFuture<Integer> combined = a.thenApply(v -> v * 2).thenCombine(b, Integer::sum);
        CompletableFuture.allOf(a, b, combined).join();

        assertEquals(250, combined.join());
    }
}
