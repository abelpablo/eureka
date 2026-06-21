package com.eureka.service;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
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
import com.eureka.runner.CliRunner;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link ArrayGeneratorService} and {@link CliRunner#buildValueIndex}.
 *
 * No Spring context is loaded — all dependencies are wired manually
 * so tests remain fast and self-contained.
 *
 * Parameterized tests cover a matrix of count, size, and range combinations
 * to validate edge cases without duplicating test logic.
 */
class ArrayGeneratorServiceTest {

    private ArrayConfig config;
    private ArrayGeneratorService service;

    @BeforeEach
    void setUp() {
        config = new ArrayConfig();
        config.setCount(5);
        config.setSize(20);
        config.setMin(0);
        config.setMax(100);
        service = new ArrayGeneratorService(config);
    }

    // -----------------------------------------------------------------------
    // Parameterized: array count
    // -----------------------------------------------------------------------

    @ParameterizedTest(name = "count={0} → generate() returns exactly {0} arrays")
    @ValueSource(ints = {1, 2, 5, 10, 20})
    @DisplayName("generate() returns exactly count arrays for various count values")
    void generatesCorrectCount(int count) {
        config.setCount(count);
        assertEquals(count, service.generate().size());
    }

    // -----------------------------------------------------------------------
    // Parameterized: array size
    // -----------------------------------------------------------------------

    @ParameterizedTest(name = "size={0} → each array has exactly {0} elements")
    @ValueSource(ints = {1, 5, 10, 20, 50})
    @DisplayName("Each array has exactly the configured size")
    void eachArrayHasCorrectSize(int size) {
        config.setSize(size);
        for (GeneratedArray array : service.generate()) {
            assertEquals(size, array.size(),
                    "Array #" + array.id() + " must have exactly " + size + " elements");
        }
    }

    // -----------------------------------------------------------------------
    // Parameterized: no intra-array duplicates across range configurations
    // -----------------------------------------------------------------------

    @ParameterizedTest(name = "range=[{0},{1}] size={2}")
    @CsvSource({
        "0,   100, 20",
        "0,    10, 10",
        "-50,  50, 15",
        "1,   200, 50",
        "0,     5,  3"
    })
    @DisplayName("No duplicates within any array across various range/size combos")
    void noDuplicatesInAnyArray(int min, int max, int size) {
        config.setMin(min);
        config.setMax(max);
        config.setSize(size);
        for (GeneratedArray array : service.generate()) {
            List<Integer> values = array.values();
            assertEquals(values.size(), new HashSet<>(values).size(),
                    "Array #" + array.id() + " must not contain duplicate values");
        }
    }

    // -----------------------------------------------------------------------
    // Parameterized: all values fall within [min, max]
    // -----------------------------------------------------------------------

    @ParameterizedTest(name = "range=[{0},{1}]")
    @CsvSource({
        "  0, 100",
        "-100, 100",
        "  1,  50",
        " 10,  20",
        "-10,  -1"
    })
    @DisplayName("All generated values fall within the configured [min, max] range")
    void allValuesWithinRange(int min, int max) {
        config.setMin(min);
        config.setMax(max);
        config.setSize(Math.min(5, max - min + 1));
        for (GeneratedArray array : service.generate()) {
            for (int value : array.values()) {
                assertTrue(value >= min && value <= max,
                        "Value " + value + " is outside [" + min + ", " + max + "]");
            }
        }
    }

    // -----------------------------------------------------------------------
    // Parameterized: sequential IDs
    // -----------------------------------------------------------------------

    @ParameterizedTest(name = "count={0} → IDs are 1..{0}")
    @ValueSource(ints = {1, 3, 7, 10})
    @DisplayName("Arrays receive sequential 1-based IDs")
    void arraysHaveSequentialIds(int count) {
        config.setCount(count);
        List<GeneratedArray> arrays = service.generate();
        for (int i = 0; i < arrays.size(); i++) {
            assertEquals(i + 1, arrays.get(i).id());
        }
    }

    // -----------------------------------------------------------------------
    // Parameterized: validation — size exceeds range
    // -----------------------------------------------------------------------

    @ParameterizedTest(name = "min={0} max={1} size={2} → IllegalStateException")
    @CsvSource({
        "0,  5, 10",
        "0,  0,  2",
        "3,  5,  5",
        "1,  1,  3"
    })
    @DisplayName("generate() throws IllegalStateException when size exceeds available range")
    void throwsWhenSizeExceedsRange(int min, int max, int size) {
        config.setMin(min);
        config.setMax(max);
        config.setSize(size);
        assertThrows(IllegalStateException.class, () -> service.generate());
    }

    // -----------------------------------------------------------------------
    // Parameterized: setCount validation
    // -----------------------------------------------------------------------

    @ParameterizedTest(name = "count={0} → IllegalArgumentException")
    @ValueSource(ints = {0, -1, -100})
    @DisplayName("setCount() throws IllegalArgumentException for non-positive values")
    void throwsOnInvalidCount(int count) {
        assertThrows(IllegalArgumentException.class, () -> config.setCount(count));
    }

    // -----------------------------------------------------------------------
    // Parameterized: setSize validation
    // -----------------------------------------------------------------------

    @ParameterizedTest(name = "size={0} → IllegalArgumentException")
    @ValueSource(ints = {0, -1, -50})
    @DisplayName("setSize() throws IllegalArgumentException for non-positive values")
    void throwsOnInvalidSize(int size) {
        assertThrows(IllegalArgumentException.class, () -> config.setSize(size));
    }

    // -----------------------------------------------------------------------
    // Parameterized: buildValueIndex — shared values map to correct array IDs
    // -----------------------------------------------------------------------

    record DuplicateCase(List<GeneratedArray> arrays, int sharedValue, List<Integer> expectedIds) {}

    static Stream<DuplicateCase> duplicateCases() {
        return Stream.of(
            new DuplicateCase(
                List.of(new GeneratedArray(1, List.of(10, 20)),
                        new GeneratedArray(2, List.of(20, 30))),
                20, List.of(1, 2)),
            new DuplicateCase(
                List.of(new GeneratedArray(1, List.of(99)),
                        new GeneratedArray(2, List.of(99)),
                        new GeneratedArray(3, List.of(99))),
                99, List.of(1, 2, 3)),
            new DuplicateCase(
                List.of(new GeneratedArray(1, List.of(5, 6)),
                        new GeneratedArray(2, List.of(7, 8)),
                        new GeneratedArray(3, List.of(5, 9))),
                5, List.of(1, 3))
        );
    }

    @ParameterizedTest(name = "value={1} found in arrays {2}")
    @MethodSource("duplicateCases")
    @DisplayName("buildValueIndex maps shared values to the correct array IDs")
    void buildValueIndexSharedValues(DuplicateCase tc) {
        Map<Integer, List<Integer>> index = CliRunner.buildValueIndex(tc.arrays());
        assertEquals(tc.expectedIds(), index.get(tc.sharedValue()));
    }

    // -----------------------------------------------------------------------
    // Standard tests (immutability, edge cases)
    // -----------------------------------------------------------------------

    @Test
    @DisplayName("Returned list is unmodifiable")
    void returnedListIsUnmodifiable() {
        assertThrows(UnsupportedOperationException.class,
                () -> service.generate().add(new GeneratedArray(99, List.of(1))));
    }

    @Test
    @DisplayName("Values list inside each GeneratedArray is unmodifiable")
    void valuesListIsUnmodifiable() {
        assertThrows(UnsupportedOperationException.class,
                () -> service.generate().get(0).values().add(999));
    }

    @Test
    @DisplayName("buildValueIndex: empty input produces empty index")
    void buildValueIndexEmptyInput() {
        assertTrue(CliRunner.buildValueIndex(List.of()).isEmpty());
    }

    @Test
    @DisplayName("buildValueIndex: all-unique values produce single-entry ID lists")
    void buildValueIndexAllUnique() {
        List<GeneratedArray> arrays = List.of(
                new GeneratedArray(1, List.of(1, 2, 3)),
                new GeneratedArray(2, List.of(4, 5, 6))
        );
        CliRunner.buildValueIndex(arrays).values()
                .forEach(ids -> assertEquals(1, ids.size()));
    }
}
