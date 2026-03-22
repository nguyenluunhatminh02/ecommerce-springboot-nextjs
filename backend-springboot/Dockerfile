# ─── Stage 1: Build ────────────────────────────────────────────────────────────
FROM maven:3.9.6-eclipse-temurin-21 AS build

WORKDIR /app

# Copy pom.xml trước để tận dụng Docker layer cache cho dependencies
COPY pom.xml .
RUN mvn dependency:go-offline -q

# Copy source code rồi build (bỏ qua tests -- chạy riêng)
COPY src ./src
RUN mvn clean package -DskipTests -q

# ─── Stage 2: Runtime ─────────────────────────────────────────────────────────
FROM eclipse-temurin:21-jre-jammy

WORKDIR /app

# Tạo user non-root để chạy app (bảo mật)
RUN groupadd -r appgroup && useradd -r -g appgroup appuser

# Copy JAR từ build stage
COPY --from=build /app/target/ecommerce-platform-1.0.0-SNAPSHOT.jar app.jar

# Tạo thư mục uploads và đặt quyền
RUN mkdir -p /app/uploads && chown -R appuser:appgroup /app

USER appuser

EXPOSE 8081

ENTRYPOINT ["java", \
    "-Djava.security.egd=file:/dev/./urandom", \
    "-jar", "app.jar"]
