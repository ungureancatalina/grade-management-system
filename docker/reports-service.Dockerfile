# ---------- stage 1: build the module with Maven ----------
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /build

# The parent pom and every module pom are copied first, so Docker can cache the
# dependency download layer and only re-run it when a pom actually changes.
COPY pom.xml .
COPY grades-service/pom.xml  grades-service/pom.xml
COPY reports-service/pom.xml reports-service/pom.xml
COPY auth-service/pom.xml    auth-service/pom.xml
COPY api-gateway/pom.xml     api-gateway/pom.xml
RUN mvn -B -q -pl reports-service -am dependency:go-offline

COPY grades-service/src  grades-service/src
COPY reports-service/src reports-service/src
COPY auth-service/src    auth-service/src
COPY api-gateway/src     api-gateway/src
RUN mvn -B -q -pl reports-service -am package -DskipTests

# ---------- stage 2: run it on a plain JRE ----------
FROM eclipse-temurin:21-jre AS runtime
WORKDIR /app

# curl is used by the docker compose healthcheck
RUN apt-get update \
 && apt-get install --no-install-recommends -y curl \
 && rm -rf /var/lib/apt/lists/*

# Run as a non root user
RUN groupadd --system spring && useradd --system --gid spring spring
COPY --from=build /build/reports-service/target/*.jar app.jar
RUN chown spring:spring app.jar
USER spring

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
