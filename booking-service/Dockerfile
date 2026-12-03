# Two stages: build the jar with the JDK, then run it on a smaller JRE-only image.

# ---- stage 1: build ----
FROM eclipse-temurin:21-jdk AS build
WORKDIR /src
# Copy the build files first and download dependencies, so this slow step is cached
# by Docker and only re-runs when pom.xml changes.
COPY mvnw pom.xml ./
COPY .mvn .mvn
RUN ./mvnw -q -B dependency:go-offline
COPY src src
RUN ./mvnw -q -B -DskipTests package

# ---- stage 2: run ----
FROM eclipse-temurin:21-jre
WORKDIR /app
RUN useradd --system app
USER app
COPY --from=build /src/target/booking-service-*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
