# syntax=docker/dockerfile:1

# ---- Build: JDK 21 + Maven Wrapper. Testes rodam em `mvnw verify`, não aqui. ----
FROM eclipse-temurin:21-jdk AS build
WORKDIR /workspace

COPY .mvn .mvn
COPY mvnw pom.xml ./
# mvnw pode chegar com CRLF (checkout no Windows): normaliza antes de executar.
RUN sed -i 's/\r$//' mvnw && chmod +x mvnw \
    && ./mvnw -B -q dependency:go-offline

COPY src src
RUN ./mvnw -B -q -DskipTests package

# ---- Runtime: JRE 21 Alpine, usuário sem privilégios ----
FROM eclipse-temurin:21-jre-alpine
RUN addgroup -S app && adduser -S app -G app
USER app
WORKDIR /app

COPY --from=build /workspace/target/company-hr-*-SNAPSHOT.jar app.jar

EXPOSE 8080
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=75"
ENTRYPOINT ["java", "-jar", "app.jar"]
