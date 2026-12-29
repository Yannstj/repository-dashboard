FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /build

COPY pom.xml .
RUN mvn -q dependency:go-offline

COPY src ./src
RUN mvn -q package -DskipTests

FROM eclipse-temurin:21-jre
WORKDIR /app

# A container must not run as root
RUN useradd --system --no-create-home appuser
# Mounted as a volume: a new volume takes the owner of this directory
RUN mkdir -p /data/images && chown appuser /data/images
USER appuser

COPY --from=build /build/target/*.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
