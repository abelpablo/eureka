package com.eureka.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import org.springframework.stereotype.Service;

import com.eureka.config.ArrayConfig;
import com.eureka.model.GeneratedArray;

/**
 * Generates a configurable number of integer arrays, each containing
 * {@code size} <strong>unique</strong> random values drawn from the
 * inclusive range [{@code min}, {@code max}].
 *
 * <p>No value ever repeats within the same array. This is enforced by
 * shuffling the complete range list and taking the first {@code size}
 * elements — O(range) time, structurally impossible to produce a duplicate.
 */
@Service
public class ArrayGeneratorService {

    private final ArrayConfig config;

    public ArrayGeneratorService(ArrayConfig config) {
        this.config = config;
    }

    /**
     * Generates and returns {@code config.count} arrays, each containing
     * {@code config.size} unique integers from {@code [config.min, config.max]}.
     *
     * @return immutable list of {@link GeneratedArray} instances
     * @throws IllegalStateException if the configuration is invalid
     */
    public List<GeneratedArray> generate() {
        config.validate();

        List<GeneratedArray> result = new ArrayList<>(config.getCount());
        for (int i = 1; i <= config.getCount(); i++) {
            result.add(new GeneratedArray(i, buildShuffledSample()));
        }
        return Collections.unmodifiableList(result);
    }

    // ---------------------------------------------------------------------------
    // Private helpers
    // ---------------------------------------------------------------------------

    /**
     * Builds one unique-value array sample:
     * <ol>
     *   <li>Fills a list with every integer in [{@code min}, {@code max}].</li>
     *   <li>Shuffles it randomly — each integer appears exactly once.</li>
     *   <li>Returns the first {@code size} elements as an unmodifiable list.</li>
     * </ol>
     * Because every element in the pool is distinct, slicing it guarantees
     * no duplicates within the resulting array.
     */
    private List<Integer> buildShuffledSample() {
        List<Integer> pool = IntStream
                .rangeClosed(config.getMin(), config.getMax())
                .boxed()
                .collect(Collectors.toCollection(ArrayList::new));

        Collections.shuffle(pool);

        return List.copyOf(pool.subList(0, config.getSize()));
    }
}
