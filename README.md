# Eureka — Array Analysis Utility

A Spring Boot CLI application that generates configurable random integer arrays and performs three analyses on them:

1. **Available Number Extraction** — finds integers in the configured range that appear in none of the arrays (multithreaded)
2. **Prime Analysis** — finds the largest prime among the available numbers
3. **Cross-Array Duplicate Detection** — identifies integers shared across multiple arrays

---

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 25 (LTS) |
| Framework | Spring Boot 4.1.0-RC1 |
| Build | Maven 3.9 |
| Testing | JUnit 5 (parameterized) |
| Coverage | JaCoCo ≥ 80% enforced |
| Container | Docker (multi-stage, non-root) |

---

## Project Structure

```
src/
├── main/java/com/eureka/
│   ├── EurekaApplication.java          # Spring Boot entry point
│   ├── config/
│   │   └── ArrayConfig.java            # @ConfigurationProperties (eureka.array.*)
│   ├── model/
│   │   └── GeneratedArray.java         # Immutable record: id + values
│   ├── runner/
│   │   └── CliRunner.java              # CommandLineRunner — orchestrates output
│   └── service/
│       ├── ArrayGeneratorService.java  # Generates N unique-value arrays
│       ├── AvailableNumberService.java # Multithreaded missing-number extraction
│       └── PrimeAnalysisService.java   # isPrime + findLargestPrime
└── test/java/com/eureka/
    ├── runner/
    │   └── CliRunnerIntegrationTest.java   # @SpringBootTest — full pipeline
    └── service/
        ├── ArrayGeneratorServiceTest.java  # 41 tests (parameterized)
        ├── AvailableNumberServiceTest.java # 33 tests (parameterized, multi-thread)
        └── PrimeAnalysisServiceTest.java   # 56 tests (parameterized)
```

---

## Configuration

All settings are controlled via `application.properties` or **environment variables**.  
Spring Boot maps `EUREKA_ARRAY_COUNT` → `eureka.array.count` automatically.

| Property | Env var | Default | Description |
|---|---|---|---|
| `eureka.array.count` | `EUREKA_ARRAY_COUNT` | `5` | Number of arrays to generate |
| `eureka.array.size` | `EUREKA_ARRAY_SIZE` | `20` | Unique integers per array |
| `eureka.array.min` | `EUREKA_ARRAY_MIN` | `0` | Inclusive range lower bound |
| `eureka.array.max` | `EUREKA_ARRAY_MAX` | `100` | Inclusive range upper bound |
| `eureka.array.threads` | `EUREKA_ARRAY_THREADS` | `4` | Worker threads for parallel extraction |

> **Constraint:** `size` must be ≤ `max − min + 1` (cannot request more unique values than the range contains).

---

## Running Locally

### Prerequisites

- JDK 25 ([Temurin](https://adoptium.net/temurin/releases/?version=25))
- Maven 3.9+

### Build & run

```bash
# Run with defaults
JAVA_HOME=/path/to/jdk-25 mvn spring-boot:run

# Override config inline
JAVA_HOME=/path/to/jdk-25 mvn spring-boot:run \
  -Dspring-boot.run.arguments="--eureka.array.count=3 --eureka.array.size=10"
```

### Tests

```bash
# Run tests only
JAVA_HOME=/path/to/jdk-25 mvn test

# Run tests + enforce coverage (≥ 80% line coverage required)
JAVA_HOME=/path/to/jdk-25 mvn verify

# Open coverage report
open target/site/jacoco/index.html
```

---

## Running with Docker

### Build the image

```bash
docker build -t eureka:latest .
```

### Run with defaults (`.env` file)

```bash
docker run --rm --env-file .env eureka:latest
```

### Run with inline overrides

```bash
docker run --rm \
  -e EUREKA_ARRAY_COUNT=3 \
  -e EUREKA_ARRAY_SIZE=10 \
  -e EUREKA_ARRAY_MIN=1 \
  -e EUREKA_ARRAY_MAX=50 \
  -e EUREKA_ARRAY_THREADS=2 \
  eureka:latest
```

### Run with Docker Compose

```bash
# Uses .env automatically
docker compose run --rm eureka
```

Edit `.env` to change defaults, or uncomment the `environment:` block in `docker-compose.yml` to pin values per environment.

---

## Sample Output

```
============================================================
  CONFIGURATION
============================================================
  Arrays  : 5
  Size    : 20
  Range   : [0, 100]
  Threads : 4

============================================================
  GENERATED ARRAYS
============================================================
  Array #1 : [44, 37, 17, 14, 67, 1, 75, 77, 19, 24, 87, 22, 25, 6, 12, 58, 51, 66, 90, 20]
  Array #2 : [67, 89, 4, 74, 96, 20, 2, 37, 30, 94, 1, 9, 18, 70, 64, 7, 31, 81, 72, 90]
  Array #3 : [96, 82, 26, 58, 55, 48, 16, 86, 87, 4, 21, 20, 88, 7, 100, 75, 41, 52, 35, 9]
  Array #4 : [38, 99, 63, 49, 37, 69, 59, 0, 32, 91, 24, 33, 93, 34, 7, 96, 61, 46, 26, 48]
  Array #5 : [74, 44, 27, 67, 72, 82, 20, 92, 37, 0, 63, 66, 58, 71, 86, 53, 68, 28, 81, 25]

============================================================
  AVAILABLE NUMBERS (not present in any array)
============================================================
  31 number(s) available:

  3, 5, 8, 10, 11, 13, 15, 23, 29, 36, 39, 40, 42, 43, 45, 47,
  50, 54, 56, 57, 60, 62, 65, 73, 76, 78, 79, 83, 84, 85, 98

============================================================
  LARGEST PRIME IN AVAILABLE NUMBERS
============================================================
  Largest prime: 83
```

If no primes exist among the available numbers:

```
============================================================
  LARGEST PRIME IN AVAILABLE NUMBERS
============================================================
  No primes found.
```

---

## Design Decisions

### Intra-array uniqueness

Each array is generated by shuffling the complete integer pool `[min, max]` with `Collections.shuffle` and taking the first `size` elements. Because every value in the pool is distinct, duplicates within the same array are structurally impossible — no post-generation deduplication needed.

### Multithreaded available-number extraction

The range `[min, max]` is partitioned into `threads` contiguous chunks. Each chunk is submitted as a `Callable` to a `FixedThreadPool`. The used-value set is built once and shared read-only across all workers (no synchronisation needed). Results are collected in order from `Future.get()` so the merged list is already sorted.

### Optional type for prime result

`PrimeAnalysisService.findLargestPrime()` returns `Optional<Integer>`. The caller (`CliRunner`) uses `ifPresentOrElse` to print either the value or `"No primes found."` — no null checks, no special sentinel values.

---

## Test Coverage

| Class | Lines | Covered | % |
|---|---|---|---|
| `PrimeAnalysisService` | 10 | 10 | 100% |
| `ArrayGeneratorService` | 14 | 14 | 100% |
| `CliRunner` | 75 | 72 | 96% |
| `ArrayConfig` | 36 | 35 | 97% |
| `AvailableNumberService` | 41 | 36 | 88% |
| `GeneratedArray` | 6 | 5 | 83% |
| **TOTAL** | **182** | **172** | **93.3%** |

Coverage is enforced at build time via JaCoCo — `mvn verify` fails if line coverage drops below **80%**.

Key testing techniques used:
- `@ValueSource` — single-parameter sweeps (counts, sizes, thread counts)
- `@CsvSource` — multi-parameter matrix (range/size combos, prime neighbours)
- `@MethodSource` — record-based structured test cases (available-number scenarios, largest-prime cases)
- `@SpringBootTest` — full integration test capturing stdout and asserting on all output sections
