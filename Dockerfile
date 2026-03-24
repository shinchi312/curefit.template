FROM maven:3.9.9-eclipse-temurin-17 AS builder
WORKDIR /app

COPY pom.xml .
COPY src ./src

RUN mvn -DskipTests clean package

FROM eclipse-temurin:17-jre
WORKDIR /app

ENV SPRING_PROFILES_ACTIVE=prod
COPY --from=builder /app/target/service-template-0.0.1-SNAPSHOT.jar /app/app.jar

EXPOSE 8181
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
