FROM maven:3.9.9-eclipse-temurin-17 AS build
WORKDIR /workspace/app

COPY app/pom.xml .
RUN mvn -B dependency:go-offline

COPY app/src ./src
RUN mvn -B clean package

FROM eclipse-temurin:17-jre-alpine
WORKDIR /opt/cloud-task-manager

RUN addgroup -S app && adduser -S app -G app
COPY --from=build /workspace/app/target/cloud-task-manager-*.jar app.jar

USER app
EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
