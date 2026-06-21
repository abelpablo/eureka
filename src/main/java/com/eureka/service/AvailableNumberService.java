package com.eureka.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.eureka.config.ArrayConfig;
import com.eureka.model.GeneratedArray;

/**
 * Identifies which integers in the configured range [{@code min}, {@code max}]
 * are completely absent from every generated array — the "available numbers".
 *
 * <h2>Multithreaded design</h2>
 * <ol>
 *   <li>All used values are collected once into a {@link Set} (read-only after
 *       construction, so safe to share across threads without synchronisation).</li>
 *   <li>The range [{@code min}, {@code max}] is split into {@code threads}
 *       contiguous partitions of roughly equal size.</li>
 *   <li>Each partition is submitted as a {@link java.util.concurrent.Callable}
 *       to a fixed-size {@link ExecutorService}; it independently filters its
 *       sub-range against the shared set.</li>
 *   <li>The per-partition results are collected from their {@link Future}s and
 *       merged into a single sorted list.</li>
 * </ol>
 *
 * <p>Thread safety is achieved by:
 * <ul>
 *   <li>Using an unmodifiable {@link Set} shared across all worker threads.</li>
 *   <li>Keeping all mutable state (the per-partition list) local to each task.</li>
 *   <li>Merging results only after all futures have completed.</li>
 * </ul>
 */
@Service
public class AvailableNumberService {

    private static final Logger log = LoggerFactory.getLogger(AvailableNumberService.class);

    private final ArrayConfig config;

    public AvailableNumberService(ArrayConfig config) {
        this.config = config;
    }

    /**
     * Returns a sorted list of integers in [{@code min}, {@code max}] that do
     * not appear in any of the supplied arrays.
     *
     * <p>The range is partitioned across {@code eureka.array.threads} worker
     * threads. Each thread scans its sub-range independently against the shared
     * read-only set of used values.
     *
     * @param arrays the generated arrays to inspect
     * @return immutable sorted list of available (missing) numbers
     * @throws RuntimeException if any worker thread is interrupted or fails
     */
    public List<Integer> findAvailable(List<GeneratedArray> arrays) {
        // Build the used-value set once — immutable after this point, safe to share
        Set<Integer> usedValues = Collections.unmodifiableSet(
                arrays.stream()
                        .flatMap(a -> a.values().stream())
                        .collect(Collectors.toSet())
        );

        int min        = config.getMin();
        int max        = config.getMax();
        int rangeSize  = max - min + 1;
        int threads    = Math.min(config.getThreads(), rangeSize); // no empty partitions

        log.info("Available-number extraction: range=[{},{}] size={} threads={}",
                min, max, rangeSize, threads);

        List<Future<List<Integer>>> futures = new ArrayList<>(threads);
        ExecutorService executor = Executors.newFixedThreadPool(threads);

        try {
            // Partition the range and submit one task per partition
            int partitionSize = (int) Math.ceil((double) rangeSize / threads);

            for (int t = 0; t < threads; t++) {
                int partitionMin = min + t * partitionSize;
                int partitionMax = Math.min(partitionMin + partitionSize - 1, max);

                if (partitionMin > max) break; // nothing left for this slot

                final int pMin = partitionMin;
                final int pMax = partitionMax;

                futures.add(executor.submit(() -> scanPartition(pMin, pMax, usedValues)));
            }

            // Collect results from each future and merge
            List<Integer> result = new ArrayList<>(rangeSize);
            for (Future<List<Integer>> future : futures) {
                result.addAll(future.get()); // blocks until partition is done
            }

            // Partitions were submitted in ascending order so the merged list is already sorted
            return Collections.unmodifiableList(result);

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Available-number extraction was interrupted", e);
        } catch (ExecutionException e) {
            throw new RuntimeException("Error in worker thread during available-number extraction", e.getCause());
        } finally {
            executor.shutdown();
        }
    }

    /**
     * Scans a sub-range [{@code partitionMin}, {@code partitionMax}] and returns
     * every integer not present in {@code usedValues}.
     *
     * <p>Runs entirely on the calling (worker) thread; no shared mutable state.
     *
     * @param partitionMin inclusive lower bound of this partition
     * @param partitionMax inclusive upper bound of this partition
     * @param usedValues   read-only set of already-used integers
     * @return ordered list of available integers within this partition
     */
    private List<Integer> scanPartition(int partitionMin, int partitionMax, Set<Integer> usedValues) {
        List<Integer> available = new ArrayList<>();
        for (int n = partitionMin; n <= partitionMax; n++) {
            if (!usedValues.contains(n)) {
                available.add(n);
            }
        }
        log.debug("Partition [{},{}] → {} available", partitionMin, partitionMax, available.size());
        return available;
    }
}
