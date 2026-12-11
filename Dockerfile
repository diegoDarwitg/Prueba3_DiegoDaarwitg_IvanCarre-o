FROM maven:3.9-eclipse-temurin-21 AS build

WORKDIR /app

COPY pom.xml .
RUN mvn dependency:go-offline -B

COPY src ./src

RUN mvn clean package -DskipTests -B


FROM eclipse-temurin:21-jre

WORKDIR /app

RUN groupadd --system appgroup \
    && useradd --system --gid appgroup appuser

COPY --from=build /app/target/*.jar app.jar

ENV APP_ENV=production
ENV APP_PORT=3001

EXPOSE 3001

USER appuser

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
