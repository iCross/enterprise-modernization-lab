# syntax=docker/dockerfile:1
FROM docker.io/library/maven:3.9.16-eclipse-temurin-25-alpine AS builder
WORKDIR /workspace

COPY pom.xml ./
COPY legacy/policy-service/pom.xml legacy/policy-service/pom.xml
COPY shared/common-utils/pom.xml shared/common-utils/pom.xml
COPY services/policy-api/pom.xml services/policy-api/pom.xml
RUN mvn -B -ntp -DskipTests dependency:go-offline

COPY legacy legacy
COPY shared shared
COPY services services
RUN mvn -B -ntp -DskipTests package

FROM docker.io/library/eclipse-temurin:25-jre-alpine
LABEL org.opencontainers.image.title="Enterprise Modernization Policy API" \
      org.opencontainers.image.description="Fictional policy modernization reference service" \
      org.opencontainers.image.source="https://github.com/example/enterprise-modernization-lab"

RUN apk upgrade --no-cache \
    && addgroup -S -g 10001 app \
    && adduser -S -D -H -u 10001 -G app app
WORKDIR /app
COPY --from=builder --chown=10001:10001 /workspace/services/policy-api/target/policy-api-*.jar app.jar

USER 10001:10001
EXPOSE 8080
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=75.0 -XX:+ExitOnOutOfMemoryError"
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
