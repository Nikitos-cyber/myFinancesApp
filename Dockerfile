FROM maven:3.9.9-eclipse-temurin-17-alpine AS builder

WORKDIR /build

COPY pom.xml .

RUN mvn dependency:go-offline -B

COPY src ./src

RUN mvn package -DskipTest

FROM eclipse-temurin:17-jre-alpine

WORKDIR /app

RUN addgroup -S appgroup && adduser -S appuser -G appgroup

RUN mkdir -p /home/app/data && chown -R appuser:appgroup /home/app/data

COPY --from=builder --chown=appuser:appgroup /build/target/*.war app.war

USER appuser

EXPOSE 8080
VOLUME /home/app/data

ENTRYPOINT ["java","-jar","app.war"]
