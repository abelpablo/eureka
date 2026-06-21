package com.eureka.runner;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.eureka.config.ArrayConfig;
import com.eureka.model.GeneratedArray;
import com.eureka.service.ArrayGeneratorService;
import com.eureka.service.AvailableNumberService;
import com.eureka.service.PrimeAnalysisService;

/**
 * Entry point for the command-line analysis pipeline.
 *
 * <p>On startup this runner:
 * <ol>
 *   <li>Generates all configured arrays via {@link ArrayGeneratorService}.
 *       Each array is guaranteed to contain no duplicate values within itself.</li>
 *   <li>Prints every array with a clearly labelled index.</li>
 *   <li>Performs availability analysis (total, even, odd counts per array).</li>
 *   <li>Performs cross-array duplicate detection — reports integers that appear
 *       in more than one array and lists which arrays share them.</li>
 * </ol>
 */
@Component
public class CliRunner implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(CliRunner.class);

    private final ArrayConfig config;
    private final ArrayGeneratorService generatorService;
    private final AvailableNumberService availableNumberService;
    private final PrimeAnalysisService primeAnalysisService;

    public CliRunner(ArrayConfig config,
                     ArrayGeneratorService generatorService,
                     AvailableNumberService availableNumberService,
                     PrimeAnalysisService primeAnalysisService) {
        this.config = config;
        this.generatorService = generatorService;
        this.availableNumberService = availableNumberService;
        this.primeAnalysisService = primeAnalysisService;
    }

    @Override
    public void run(String... args) {
        List<GeneratedArray> arrays = generatorService.generate();

        printConfig();
        printArrays(arrays);
        printAvailableNumbers(availableNumberService.findAvailable(arrays));
        printLargestPrime(availableNumberService.findAvailable(arrays));
    }

    // ---------------------------------------------------------------------------
    // Configuration banner
    // ---------------------------------------------------------------------------

    private void printConfig() {
        printSectionHeader("CONFIGURATION");
        System.out.printf("  Arrays  : %d%n",   config.getCount());
        System.out.printf("  Size    : %d%n",   config.getSize());
        System.out.printf("  Range   : [%d, %d]%n", config.getMin(), config.getMax());
        System.out.printf("  Threads : %d%n",   config.getThreads());
        System.out.println();
    }

    // ---------------------------------------------------------------------------
    // Array display
    // ---------------------------------------------------------------------------

    private void printArrays(List<GeneratedArray> arrays) {
        printSectionHeader("GENERATED ARRAYS");
        for (GeneratedArray array : arrays) {
            System.out.printf("  Array #%d : %s%n", array.id(), array.values());
        }
        System.out.println();
    }

    // ---------------------------------------------------------------------------
    // Available number extraction
    // ---------------------------------------------------------------------------

    private void printAvailableNumbers(List<Integer> available) {
        printSectionHeader("AVAILABLE NUMBERS (not present in any array)");
        if (available.isEmpty()) {
            System.out.println("  Every number in the range is covered — no available numbers.");
        } else {
            System.out.printf("  %d number(s) available:%n%n", available.size());
            String values = available.stream()
                    .map(Object::toString)
                    .collect(Collectors.joining(", "));
            System.out.println("  " + values);
        }
        System.out.println();
    }

    // ---------------------------------------------------------------------------
    // Largest prime from available numbers
    // ---------------------------------------------------------------------------

    private void printLargestPrime(List<Integer> available) {
        printSectionHeader("LARGEST PRIME IN AVAILABLE NUMBERS");
        primeAnalysisService.findLargestPrime(available)
                .ifPresentOrElse(
                        prime -> System.out.printf("  Largest prime: %d%n", prime),
                        ()    -> System.out.println("  No primes found.")
                );
        System.out.println();
    }

    // ---------------------------------------------------------------------------
    // Cross-array duplicate index (used by tests and CliRunnerIntegrationTest)
    // ---------------------------------------------------------------------------

    /**
     * Builds an index mapping each integer value to the list of array IDs it appears in.
     *
     * @param arrays the generated arrays
     * @return map of value → list of array IDs (in order of appearance)
     */
    public static Map<Integer, List<Integer>> buildValueIndex(List<GeneratedArray> arrays) {
        Map<Integer, List<Integer>> index = new HashMap<>();
        for (GeneratedArray array : arrays) {
            for (int value : array.values()) {
                index.computeIfAbsent(value, k -> new ArrayList<>()).add(array.id());
            }
        }
        return index;
    }

    // ---------------------------------------------------------------------------
    // Formatting helpers
    // ---------------------------------------------------------------------------

    private static void printSectionHeader(String title) {
        String line = "=".repeat(60);
        System.out.println(line);
        System.out.println("  " + title);
        System.out.println(line);
    }
}
