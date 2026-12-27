# Build all backend services
FROM maven:3.9.9-eclipse-temurin-17 AS build

WORKDIR /workspace
COPY . .

RUN mvn -B -DskipTests package

# Common Java runtime
FROM eclipse-temurin:17-jre-jammy AS runtime

WORKDIR /app

RUN apt-get update \
    && apt-get install -y --no-install-recommends curl \
    && rm -rf /var/lib/apt/lists/*

ENTRYPOINT ["java", "-jar", "/app/app.jar"]

# Catalog Service
FROM runtime AS catalog
COPY --from=build /workspace/catalog-service/target/*.jar /app/app.jar

# Payment Service
FROM runtime AS payments
COPY --from=build /workspace/payments-service/target/*.jar /app/app.jar

# Order Service
FROM runtime AS orders
COPY --from=build /workspace/orders-service/target/*.jar /app/app.jar

# Orders BFF
FROM runtime AS bff

COPY --from=build /workspace/orders-bff/target/*.jar /app/app.jar
