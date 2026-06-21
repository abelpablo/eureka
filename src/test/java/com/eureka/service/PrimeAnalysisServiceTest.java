package com.eureka.service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link PrimeAnalysisService}.
 *
 * Parameterized tests cover a comprehensive set of known primes, known composites,
 * and edge cases for both {@code isPrime} and {@code findLargestPrime}.
 */
class PrimeAnalysisServiceTest {

    private PrimeAnalysisService service;

    @BeforeEach
    void setUp() {
        service = new PrimeAnalysisService();
    }

    // -----------------------------------------------------------------------
    // Parameterized: isPrime — known primes
    // -----------------------------------------------------------------------

    @ParameterizedTest(name = "{0} is prime")
    @ValueSource(ints = {2, 3, 5, 7, 11, 13, 17, 19, 23, 29, 31, 37, 41, 43, 47, 97})
    @DisplayName("isPrime returns true for known prime numbers")
    void isPrimeReturnsTrueForPrimes(int n) {
        assertTrue(service.isPrime(n), n + " should be identified as prime");
    }

    // -----------------------------------------------------------------------
    // Parameterized: isPrime — known composites and edge cases
    // -----------------------------------------------------------------------

    @ParameterizedTest(name = "{0} is not prime")
    @ValueSource(ints = {-10, -1, 0, 1, 4, 6, 8, 9, 10, 12, 15, 16, 25, 49, 100})
    @DisplayName("isPrime returns false for non-prime numbers")
    void isPrimeReturnsFalseForNonPrimes(int n) {
        assertFalse(service.isPrime(n), n + " should not be identified as prime");
    }

    // -----------------------------------------------------------------------
    // Parameterized: findLargestPrime — expected largest prime per input
    // -----------------------------------------------------------------------

    record LargestPrimeCase(List<Integer> input, Integer expectedPrime) {}

    static Stream<LargestPrimeCase> largestPrimeCases() {
        return Stream.of(
            new LargestPrimeCase(List.of(4, 6, 8, 13, 17, 20),   17),
            new LargestPrimeCase(List.of(2, 3, 5, 7, 11, 97),    97),
            new LargestPrimeCase(List.of(7),                       7),
            new LargestPrimeCase(List.of(2),                       2),
            new LargestPrimeCase(List.of(10, 2, 50, 3, 99),       3),
            new LargestPrimeCase(List.of(0, 1, 4, 9, 6, 89, 90), 89)
        );
    }

    @ParameterizedTest(name = "input={0} → largest prime={1}")
    @MethodSource("largestPrimeCases")
    @DisplayName("findLargestPrime returns the correct largest prime")
    void findLargestPrimeCorrectValue(LargestPrimeCase tc) {
        Optional<Integer> result = service.findLargestPrime(tc.input());
        assertTrue(result.isPresent(), "Expected a prime to be found in " + tc.input());
        assertEquals(tc.expectedPrime(), result.get());
    }

    // -----------------------------------------------------------------------
    // Parameterized: findLargestPrime — inputs with no primes
    // -----------------------------------------------------------------------

    @ParameterizedTest(name = "input={0} → no prime found")
    @MethodSource("noPrimeCases")
    @DisplayName("findLargestPrime returns empty when no primes exist")
    void findLargestPrimeEmptyForNoPrimes(List<Integer> input) {
        assertTrue(service.findLargestPrime(input).isEmpty(),
                "Expected no prime in " + input);
    }

    static Stream<List<Integer>> noPrimeCases() {
        return Stream.of(
            List.of(),
            List.of(0),
            List.of(1),
            List.of(0, 1),
            List.of(4, 6, 8, 9, 10),
            List.of(-5, -3, -1, 0, 1)
        );
    }

    // -----------------------------------------------------------------------
    // Parameterized: isPrime boundary — numbers around known primes
    // -----------------------------------------------------------------------

    @ParameterizedTest(name = "prime={0}: below={1} is composite")
    @CsvSource({
        " 5,  4,  6",
        "11, 10, 12",
        "23, 22, 24",
        "47, 46, 48",
        "97, 96, 98"
    })
    @DisplayName("Number immediately below a prime is always composite")
    void numberBelowPrimeIsComposite(int prime, int below, int above) {
        assertTrue(service.isPrime(prime),  prime + " must be prime");
        assertFalse(service.isPrime(below), below + " should not be prime");
    }

    @ParameterizedTest(name = "prime={0}: above={2} is composite")
    @CsvSource({
        " 5,  4,  6",
        "11, 10, 12",
        "23, 22, 24",
        "47, 46, 48",
        "97, 96, 98"
    })
    @DisplayName("Number immediately above these selected primes is always composite")
    void numberAbovePrimeIsComposite(int prime, int below, int above) {
        assertTrue(service.isPrime(prime),  prime + " must be prime");
        assertFalse(service.isPrime(above), above + " should not be prime");
    }

    // -----------------------------------------------------------------------
    // Standard edge-case tests
    // -----------------------------------------------------------------------

    @Test
    @DisplayName("findLargestPrime on empty list returns empty Optional")
    void findLargestPrimeEmptyList() {
        assertTrue(service.findLargestPrime(List.of()).isEmpty());
    }

    @Test
    @DisplayName("findLargestPrime returns the only element when it is prime")
    void findLargestPrimeSinglePrime() {
        assertEquals(Optional.of(7), service.findLargestPrime(List.of(7)));
    }

    @Test
    @DisplayName("2 is the only even prime")
    void twoIsOnlyEvenPrime() {
        assertTrue(service.isPrime(2));
        assertFalse(service.isPrime(4));
        assertFalse(service.isPrime(6));
    }
}
