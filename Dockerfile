# ---------------------------------------------------------------------------
# Stage 1 – Build
# ---------------------------------------------------------------------------
FROM maven:3.9-eclipse-temurin-25 AS builder

WORKDIR /app

# Cache dependency resolution separately from source compilation
COPY pom.xml .
RUN mvn dependency:go-offline -q

COPY src ./src
RUN mvn package -DskipTests -q

# ---------------------------------------------------------------------------
# Stage 2 – Runtime
# ---------------------------------------------------------------------------
FROM eclipse-temurin:25-jre AS runner

WORKDIR /app

# Use a non-root user for security
RUN addgroup --system eureka && adduser --system --ingroup eureka eureka
USER eureka

COPY --from=builder /app/target/eureka-1.0.0.jar app.jar

ENTRYPOINT ["java", "-jar", "app.jar"]
