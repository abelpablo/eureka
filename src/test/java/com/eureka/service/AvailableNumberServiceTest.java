package com.eureka.service;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import com.eureka.config.ArrayConfig;
import com.eureka.model.GeneratedArray;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link AvailableNumberService}.
 *
 * Parameterized tests validate correctness across a range of configurations,
 * thread counts, and partition-boundary edge cases.
 */
class AvailableNumberServiceTest {

    private ArrayConfig config;
    private AvailableNumberService service;

    @BeforeEach
    void setUp() {
        config = new ArrayConfig();
        config.setMin(1);
        config.setMax(10);
        config.setSize(5);
        config.setCount(1);
        config.setThreads(4);
        service = new AvailableNumberService(config);
    }

    // -----------------------------------------------------------------------
    // Parameterized: correctness across ranges — no arrays provided
    // -----------------------------------------------------------------------

    @ParameterizedTest(name = "range=[{0},{1}] with no arrays → all {2} values returned")
    @CsvSource({
        " 1,  5,  5",
        " 0, 10, 11",
        "-5,  5, 11",
        "50, 50,  1",
        " 1,  1,  1"
    })
    @DisplayName("Returns the full range when no arrays are provided")
    void returnsFullRangeWithNoArrays(int min, int max, int expectedSize) {
        config.setMin(min);
        config.setMax(max);
        config.setSize(1);
        List<Integer> available = service.findAvailable(List.of());
        assertEquals(expectedSize, available.size());
        assertEquals(min, available.get(0));
        assertEquals(max, available.get(available.size() - 1));
    }

    // -----------------------------------------------------------------------
    // Parameterized: specific values excluded correctly
    // -----------------------------------------------------------------------

    record AvailableCase(int min, int max, List<Integer> used, List<Integer> expected) {}

    static Stream<AvailableCase> availableCases() {
        return Stream.of(
            new AvailableCase(1, 10, List.of(1, 2, 3, 4, 5),    List.of(6, 7, 8, 9, 10)),
            new AvailableCase(1, 10, List.of(6, 7, 8, 9, 10),   List.of(1, 2, 3, 4, 5)),
            new AvailableCase(1,  5, List.of(2, 4),              List.of(1, 3, 5)),
            new AvailableCase(0,  4, List.of(0, 1, 2, 3, 4),    List.of()),
            new AvailableCase(1,  3, List.of(),                  List.of(1, 2, 3))
        );
    }

    @ParameterizedTest(name = "range=[{0},{1}] used={2} → expected={3}")
    @MethodSource("availableCases")
    @DisplayName("findAvailable returns correct missing values")
    void findAvailableCorrectness(AvailableCase tc) {
        config.setMin(tc.min());
        config.setMax(tc.max());
        config.setSize(Math.max(1, tc.used().size()));
        List<GeneratedArray> arrays = tc.used().isEmpty()
                ? List.of()
                : List.of(new GeneratedArray(1, tc.used()));
        assertEquals(tc.expected(), service.findAvailable(arrays));
    }

    // -----------------------------------------------------------------------
    // Parameterized: result is always sorted
    // -----------------------------------------------------------------------

    @ParameterizedTest(name = "threads={0} → result must be sorted")
    @ValueSource(ints = {1, 2, 4, 8})
    @DisplayName("Result is sorted ascending regardless of thread count")
    void resultIsSortedForAnyThreadCount(int threads) {
        config.setThreads(threads);
        List<GeneratedArray> arrays = List.of(new GeneratedArray(1, List.of(3, 5, 7)));
        List<Integer> available = service.findAvailable(arrays);
        assertEquals(available.stream().sorted().toList(), available,
                "Result must be sorted for threads=" + threads);
    }

    // -----------------------------------------------------------------------
    // Parameterized: consistent results across thread counts
    // -----------------------------------------------------------------------

    @ParameterizedTest(name = "threads={0} produces same result as single-threaded baseline")
    @ValueSource(ints = {1, 2, 3, 4, 8, 16})
    @DisplayName("findAvailable returns identical results for any thread count")
    void resultsIdenticalAcrossThreadCounts(int threads) {
        List<GeneratedArray> arrays = List.of(
                new GeneratedArray(1, List.of(2, 4, 6, 8, 10))
        );

        config.setThreads(1);
        List<Integer> baseline = service.findAvailable(arrays);

        config.setThreads(threads);
        assertEquals(baseline, service.findAvailable(arrays),
                "Thread count " + threads + " produced a different result");
    }

    // -----------------------------------------------------------------------
    // Parameterized: thread count vs range-size edge cases
    // -----------------------------------------------------------------------

    @ParameterizedTest(name = "threads={0} with range [1,5]")
    @ValueSource(ints = {5, 10, 50, 100})
    @DisplayName("Thread count >= range size is clamped safely — no empty partition errors")
    void threadCountAtOrAboveRangeSizeIsSafe(int threads) {
        config.setMin(1);
        config.setMax(5);
        config.setThreads(threads);
        List<GeneratedArray> arrays = List.of(new GeneratedArray(1, List.of(2, 4)));
        assertEquals(List.of(1, 3, 5), service.findAvailable(arrays));
    }

    // -----------------------------------------------------------------------
    // Parameterized: no duplicates in result for various thread counts
    // -----------------------------------------------------------------------

    @ParameterizedTest(name = "threads={0} → no duplicate values in result")
    @ValueSource(ints = {1, 2, 4, 7})
    @DisplayName("Result never contains duplicate values regardless of thread count")
    void noDuplicatesInResult(int threads) {
        config.setMin(0);
        config.setMax(100);
        config.setThreads(threads);
        List<GeneratedArray> arrays = List.of(new GeneratedArray(1, List.of(10, 20, 30)));
        List<Integer> available = service.findAvailable(arrays);
        Set<Integer> distinct = available.stream().collect(Collectors.toSet());
        assertEquals(distinct.size(), available.size(),
                "Duplicate values found for threads=" + threads);
    }

    // -----------------------------------------------------------------------
    // Standard / edge-case tests
    // -----------------------------------------------------------------------

    @Test
    @DisplayName("Returns empty list when all range values are covered")
    void emptyWhenAllValuesCovered() {
        config.setMin(1);
        config.setMax(5);
        List<GeneratedArray> arrays = List.of(
                new GeneratedArray(1, List.of(1, 2, 3)),
                new GeneratedArray(2, List.of(4, 5))
        );
        assertTrue(service.findAvailable(arrays).isEmpty());
    }

    @Test
    @DisplayName("Values spread across multiple arrays are all excluded")
    void valuesAcrossMultipleArraysAreExcluded() {
        List<GeneratedArray> arrays = List.of(
                new GeneratedArray(1, List.of(1, 2, 3)),
                new GeneratedArray(2, List.of(8, 9, 10))
        );
        assertEquals(List.of(4, 5, 6, 7), service.findAvailable(arrays));
    }

    @Test
    @DisplayName("Repeated calls on the same input are deterministic (no race condition)")
    void repeatedCallsAreDeterministic() {
        config.setMin(0);
        config.setMax(999);
        config.setSize(20);
        config.setThreads(8);
        List<Integer> used = IntStream.rangeClosed(0, 499).boxed().toList();
        List<GeneratedArray> arrays = List.of(new GeneratedArray(1, used));
        List<Integer> expected = IntStream.rangeClosed(500, 999).boxed().toList();
        for (int run = 0; run < 5; run++) {
            assertEquals(expected, service.findAvailable(arrays),
                    "Run " + run + " produced a different result");
        }
    }

    @Test
    @DisplayName("Large range across all CPU cores returns correct result")
    void largeRangeMultithreaded() {
        config.setMin(1);
        config.setMax(10_000);
        config.setSize(20);
        config.setThreads(Runtime.getRuntime().availableProcessors());
        List<Integer> evens = IntStream.rangeClosed(1, 10_000)
                .filter(n -> n % 2 == 0).boxed().toList();
        List<GeneratedArray> arrays = List.of(new GeneratedArray(1, evens));
        List<Integer> expected = IntStream.rangeClosed(1, 10_000)
                .filter(n -> n % 2 != 0).boxed().toList();
        assertEquals(expected, service.findAvailable(arrays));
    }

    @Test
    @DisplayName("Result list is unmodifiable")
    void resultListIsUnmodifiable() {
        assertThrows(UnsupportedOperationException.class,
                () -> service.findAvailable(List.of()).add(999));
    }
}
