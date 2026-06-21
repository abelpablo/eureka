package com.eureka.model;

import java.util.List;

/**
 * Immutable value type representing a single generated array.
 *
 * @param id      1-based identifier assigned at generation time
 * @param values  unmodifiable list of unique integers
 */
public record GeneratedArray(int id, List<Integer> values) {

    public GeneratedArray {
        if (values == null) {
            throw new IllegalArgumentException("values must not be null");
        }
        // Defensive copy – callers may pass a mutable list
        values = List.copyOf(values);
    }

    /** Convenience accessor matching idiomatic Java naming. */
    public int size() {
        return values.size();
    }
}
