package com.eureka.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

/**
 * Analyses a list of integers for prime numbers.
 *
 * <p>Exposed as a Spring {@code @Service} so it can be injected wherever
 * prime analysis is needed. All methods are pure (no mutable state).
 */
@Service
public class PrimeAnalysisService {

    /**
     * Returns the largest prime number in {@code numbers}, or
     * {@link Optional#empty()} if no prime exists.
     *
     * @param numbers the candidate integers to inspect
     * @return an {@link Optional} containing the largest prime, or empty
     */
    public Optional<Integer> findLargestPrime(List<Integer> numbers) {
        return numbers.stream()
                .filter(this::isPrime)
                .max(Integer::compareTo);
    }

    /**
     * Deterministic primality test for non-negative integers.
     *
     * @param n candidate integer
     * @return {@code true} if {@code n} is a prime number
     */
    public boolean isPrime(int n) {
        if (n < 2) return false;
        if (n == 2) return true;
        if (n % 2 == 0) return false;
        for (int i = 3; (long) i * i <= n; i += 2) {
            if (n % i == 0) return false;
        }
        return true;
    }
}
