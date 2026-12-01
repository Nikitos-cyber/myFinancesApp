FROM maven:3.9.9-eclipse-temurin-17-alpine AS builder

WORKDIR /build

COPY pom.xml .

RUN mvn dependency:go-offline -B

COPY src ./src

RUN mvn package -DskipTests

FROM  tomcat:9.0-jre17-temurin

RUN rm -rf /usr/local/tomcat/webapps/*

RUN gruopadd -r appgroup && useradd -r -g appgroup -d /home/app -m appuser \
    && mkdir -p /home/app/data && chown -R appuser:appgroup /home/app/data /usr/local/tomcat


COPY --from=builder --chown=appuser:appgroup /build/target/*.war /usr/local/tomcat/webapps/ROOT.war

USER appuser

ENV CATALINA_OPTS="-Duser.home=/home/app/data"

EXPOSE 8080
VOLUME /home/app/data

