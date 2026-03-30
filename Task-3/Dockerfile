FROM maven:3.9.9-eclipse-temurin-17 AS build

WORKDIR /app

COPY pom.xml .
COPY config ./config
COPY src ./src

RUN mvn clean package -DskipTests -DfinalName=web

FROM tomcat:10.1-jdk17-temurin

RUN rm -rf /usr/local/tomcat/webapps/*

COPY --from=build /app/src/web/target/web.war /usr/local/tomcat/webapps/

EXPOSE 8080