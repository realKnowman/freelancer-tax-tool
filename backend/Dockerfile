# -------- BUILD STAGE --------
FROM maven:3.9.6-eclipse-temurin-21 AS builder
WORKDIR /app
COPY pom.xml .
RUN mvn -B dependency:go-offline

# Copy the rest of the project
COPY src ./src

# 🧩 Build in production mode so Vaadin frontend bundle is created
RUN mvn -B clean package -Pproduction -DskipTests

# -------- RUNTIME STAGE --------
FROM eclipse-temurin:21-jre-jammy
WORKDIR /app
COPY --from=builder /app/target/*.jar app.jar

# Reduce startup memory footprint
ENV JAVA_OPTS="-Xms256m -Xmx512m"

EXPOSE 8080
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
