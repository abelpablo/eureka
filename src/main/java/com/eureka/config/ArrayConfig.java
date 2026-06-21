package com.eureka.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Configuration properties for random array generation.
 * Bound from the "eureka.array" prefix in application.properties.
 */
@ConfigurationProperties(prefix = "eureka.array")
public class ArrayConfig {

    /** Number of arrays to generate. */
    private int count = 5;

    /** Number of unique elements in each array. */
    private int size = 20;

    /** Inclusive lower bound of the random integer range. */
    private int min = 0;

    /** Inclusive upper bound of the random integer range. */
    private int max = 100;

    /** Number of threads used for parallel available-number extraction. */
    private int threads = Runtime.getRuntime().availableProcessors();

    public int getCount() {
        return count;
    }

    public void setCount(int count) {
        if (count < 1) {
            throw new IllegalArgumentException("count must be >= 1, got: " + count);
        }
        this.count = count;
    }

    public int getSize() {
        return size;
    }

    public void setSize(int size) {
        if (size < 1) {
            throw new IllegalArgumentException("size must be >= 1, got: " + size);
        }
        this.size = size;
    }

    public int getMin() {
        return min;
    }

    public void setMin(int min) {
        this.min = min;
    }

    public int getMax() {
        return max;
    }

    public void setMax(int max) {
        this.max = max;
    }

    public int getThreads() {
        return threads;
    }

    public void setThreads(int threads) {
        if (threads < 1) {
            throw new IllegalArgumentException("threads must be >= 1, got: " + threads);
        }
        this.threads = threads;
    }

    /**
     * Returns the total number of integers in the inclusive range [min, max].
     */
    public int rangeSize() {
        return max - min + 1;
    }

    /**
     * Validates that there are enough distinct integers in [min, max] to fill
     * an array of the requested size.
     */
    public void validate() {
        if (max <= min) {
            throw new IllegalStateException(
                    String.format("eureka.array.max (%d) must be greater than eureka.array.min (%d)", max, min));
        }
        if (size > rangeSize()) {
            throw new IllegalStateException(
                    String.format(
                            "eureka.array.size (%d) exceeds the number of distinct integers in [%d, %d] (%d)",
                            size, min, max, rangeSize()));
        }
    }
}
