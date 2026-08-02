# --- Stage 1: Build ---
FROM gradle:jdk25 AS build
WORKDIR /home/app
COPY . .
# Change "build" to "bootJar" here:
RUN ./gradlew build -x test

# --- Stage 2: Runner ---
FROM eclipse-temurin:25-jre-alpine AS runner
WORKDIR  /home/app
# Because only one JAR was generated, a simple wildcard works safely:
COPY --from=build /home/app/build/libs/*.jar app.jar
EXPOSE 9000
ENTRYPOINT ["java", "-jar", "app.jar"]
ENV SERVER_PORT=9000
