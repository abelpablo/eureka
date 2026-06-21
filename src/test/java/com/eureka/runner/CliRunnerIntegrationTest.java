package com.eureka.runner;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

import com.eureka.model.GeneratedArray;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests for {@link CliRunner}.
 *
 * <p>Uses {@code @SpringBootTest} to load the full application context,
 * which also exercises the {@code CommandLineRunner} pipeline end-to-end.
 * Stdout is captured so section headers and key output lines can be asserted.
 */
@SpringBootTest
@TestPropertySource(properties = {
    "eureka.array.count=3",
    "eureka.array.size=10",
    "eureka.array.min=1",
    "eureka.array.max=50",
    "eureka.array.threads=2"
})
class CliRunnerIntegrationTest {

    @Autowired
    private CliRunner cliRunner;

    private final ByteArrayOutputStream captured = new ByteArrayOutputStream();
    private PrintStream originalOut;

    @BeforeEach
    void redirectStdout() {
        originalOut = System.out;
        System.setOut(new PrintStream(captured));
    }

    @AfterEach
    void restoreStdout() {
        System.setOut(originalOut);
    }

    // -----------------------------------------------------------------------
    // Full pipeline run
    // -----------------------------------------------------------------------

    @Test
    @DisplayName("run() prints all required section headers")
    void runPrintsAllSectionHeaders() throws Exception {
        cliRunner.run();
        String output = captured.toString();

        assertAll(
            () -> assertTrue(output.contains("CONFIGURATION"),     "Missing CONFIGURATION section"),
            () -> assertTrue(output.contains("GENERATED ARRAYS"),  "Missing GENERATED ARRAYS section"),
            () -> assertTrue(output.contains("AVAILABLE NUMBERS"), "Missing AVAILABLE NUMBERS section"),
            () -> assertTrue(output.contains("LARGEST PRIME"),     "Missing LARGEST PRIME section")
        );
    }

    @Test
    @DisplayName("run() prints exactly 3 array lines (count=3)")
    void runPrintsCorrectArrayCount() throws Exception {
        cliRunner.run();
        long arrayLines = captured.toString().lines()
                .filter(l -> l.matches("  Array #\\d+ :.*"))
                .count();
        assertEquals(3, arrayLines, "Expected exactly 3 generated array lines");
    }

    @Test
    @DisplayName("run() prints 'Largest prime' or 'No primes found'")
    void runPrintsLargestPrimeOrNone() throws Exception {
        cliRunner.run();
        String output = captured.toString();
        assertTrue(
            output.contains("Largest prime:") || output.contains("No primes found."),
            "Expected prime result line in output"
        );
    }

    @Test
    @DisplayName("run() produces output with the separator line")
    void runPrintsSeparatorLines() throws Exception {
        cliRunner.run();
        assertTrue(captured.toString().contains("=".repeat(60)));
    }

    // -----------------------------------------------------------------------
    // buildValueIndex — parameterized unit coverage via integration class
    // -----------------------------------------------------------------------

    @ParameterizedTest(name = "shared value {2} should appear in {3}")
    @CsvSource({
        "1, '10,20,30', '30,40,50', 30, '1,2'",
        "1, '1,2,3',   '4,5,6',     1,  '1'"
    })
    @DisplayName("buildValueIndex maps values to correct array IDs")
    void buildValueIndexMapping(int id1, String vals1Csv, String vals2Csv,
                                int targetValue, String expectedIdsCsv) {
        List<Integer> v1 = parseInts(vals1Csv);
        List<Integer> v2 = parseInts(vals2Csv);
        List<GeneratedArray> arrays = List.of(
                new GeneratedArray(1, v1),
                new GeneratedArray(2, v2)
        );

        Map<Integer, List<Integer>> index = CliRunner.buildValueIndex(arrays);
        List<Integer> expectedIds = parseInts(expectedIdsCsv);

        assertEquals(expectedIds, index.get(targetValue));
    }

    // -----------------------------------------------------------------------
    // Autowired context sanity
    // -----------------------------------------------------------------------

    @Test
    @DisplayName("Configuration banner shows the externally injected property values")
    void configBannerShowsInjectedValues() throws Exception {
        cliRunner.run();
        String output = captured.toString();
        // @TestPropertySource sets count=3, size=10, min=1, max=50, threads=2
        assertAll(
            () -> assertTrue(output.contains("Arrays  : 3"),      "count not reflected in config banner"),
            () -> assertTrue(output.contains("Size    : 10"),     "size not reflected in config banner"),
            () -> assertTrue(output.contains("Range   : [1, 50]"),"range not reflected in config banner"),
            () -> assertTrue(output.contains("Threads : 2"),      "threads not reflected in config banner")
        );
    }

    @Test
    @DisplayName("CliRunner bean is present in the application context")
    void cliRunnerBeanExists() {
        assertNotNull(cliRunner, "CliRunner must be autowired from the application context");
    }

    // -----------------------------------------------------------------------
    // Helper
    // -----------------------------------------------------------------------

    private List<Integer> parseInts(String csv) {
        return List.of(csv.split(","))
                .stream()
                .map(String::trim)
                .map(Integer::parseInt)
                .toList();
    }
}
