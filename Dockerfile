# Java 21 is the project's supported baseline; changing the LTS requires an explicit project
# decision across Maven, CI, and all runtime images.
# Builds only the `app` module (Spring Boot) -- `email-lambda` (Quarkus) has its own,
# separate build/deploy story and doesn't belong in this image. Build context is the repo
# root (not app/) so the reactor's root pom.xml is available; see docker-compose.yml.
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /build
COPY pom.xml .
COPY app/pom.xml app/pom.xml
# The reactor pom.xml lists email-lambda, email-service and config-server as modules too --
# Maven needs to read their pom.xml even though -pl app below only builds/packages the app
# module.
COPY email-lambda/pom.xml email-lambda/pom.xml
COPY email-service/pom.xml email-service/pom.xml
COPY config-server/pom.xml config-server/pom.xml
RUN mvn -B -pl app -am dependency:go-offline
# app/pom.xml's openapi-generator-maven-plugin and maven-resources-plugin both read
# ../docs/openapi.yaml (relative to the app module) during `package` -- without this, the
# build fails as soon as it reaches generate-sources, in every profile, not just blackbox.
COPY docs docs
COPY app/src app/src
RUN mvn -B -pl app -am package -DskipTests

# What both images below share. The application runs as an unprivileged user; the files in /app stay
# owned by root, so the process can read them but not change them.
FROM eclipse-temurin:21-jre AS runtime
RUN groupadd --system app && useradd --system --gid app --no-create-home --shell /usr/sbin/nologin app
WORKDIR /app
COPY --from=build /build/app/target/*.jar app.jar
USER app
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]

# JaCoCo's runtime agent + CLI (spec 05-014), only for docker-compose.blackbox.yml, which selects
# this stage and attaches the agent via JAVA_TOOL_OPTIONS.
FROM runtime AS blackbox
COPY --from=build /build/app/target/jacoco/jacocoagent.jar /app/jacocoagent.jar
COPY --from=build /build/app/target/jacoco/jacococli.jar /app/jacococli.jar

# The image for every other environment, without test tools. Keep it last: a build without --target
# uses the last stage.
FROM runtime AS production
