# Imagen de produccion del backend MaintenPro. No contiene secretos:
# la configuracion se entrega mediante variables de entorno.
FROM maven:3.9-eclipse-temurin-25 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -B -q dependency:go-offline
COPY src ./src
RUN mvn -B -q package -DskipTests

FROM eclipse-temurin:25-jre
WORKDIR /app
RUN useradd --system maintenpro
COPY --from=build /app/target/*.jar app.jar
USER maintenpro
EXPOSE 8080
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "app.jar"]
