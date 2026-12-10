# Compilación con Maven y Java 21
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /workspace

COPY pom.xml ./
COPY src ./src
RUN mvn -B -DskipTests clean package

# Imagen de ejecución reducida
FROM eclipse-temurin:21-jre
WORKDIR /app

RUN useradd --system --uid 10001 --create-home springapp
COPY --from=build /workspace/target/futurjob-0.0.1-SNAPSHOT.jar /app/futurjob.jar

USER 10001
EXPOSE 8080
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75.0", "-jar", "/app/futurjob.jar"]
