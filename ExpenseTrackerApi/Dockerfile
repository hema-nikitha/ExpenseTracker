# ---------- Stage 1: build the jar with Maven ----------
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app

# Copy pom.xml first and download libraries (Docker caches this step)
COPY pom.xml .
RUN mvn -q dependency:go-offline

# Now copy the code and build the jar (tests run in CI later)
COPY src ./src
RUN mvn -q package -DskipTests

# ---------- Stage 2: run the jar with only Java ----------
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/expense-tracker-api-1.0.0.jar app.jar

# Inside the container, expenses.txt and users.txt live in /data
ENV EXPENSE_DATADIR=/data
VOLUME /data

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]