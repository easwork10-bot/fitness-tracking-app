# Reproducible build/test tooling. Source stays Java 8-compatible via --release.
FROM maven:3.9.9-eclipse-temurin-11@sha256:8d3b35643e52d707b16a3e9b52698be1b75c2b45beb5d0e37d35e881f0a18ced AS build
WORKDIR /workspace
COPY pom.xml ./
COPY src ./src
RUN mvn -B clean verify

FROM scratch AS artifacts
COPY --from=build /workspace/target/fitness-tracking-app.jar /fitness-tracking-app.jar
COPY --from=build /workspace/target/surefire-reports /test-reports

# No display server: the default image reruns headless tests, not Swing.
FROM build AS verification
CMD ["mvn", "-B", "-o", "test"]
