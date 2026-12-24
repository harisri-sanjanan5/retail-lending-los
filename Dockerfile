FROM maven:3.9-eclipse-temurin-8 AS build
WORKDIR /workspace
COPY pom.xml .
RUN mvn -B -q dependency:go-offline
COPY src ./src
RUN mvn -B -q package -DskipTests

FROM eclipse-temurin:8-jre
RUN useradd --system --uid 10001 los
WORKDIR /app
COPY --from=build /workspace/target/retail-lending-los-*.jar /app/retail-lending-los.jar
USER los
EXPOSE 8082
ENTRYPOINT ["java", "-jar", "/app/retail-lending-los.jar"]
