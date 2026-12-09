FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /src
COPY . .
RUN mvn -q -B -pl telemetry-service -am -DskipTests package

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /src/telemetry-service/target/classes /app/classes
COPY --from=build /src/telemetry-service/target/lib /app/lib
EXPOSE 9090
# Le capteur IoT reutilise la meme image (voir docker-compose : sensor-simulator)
ENTRYPOINT ["java","-cp","/app/classes:/app/lib/*","com.msd.healthcare.telemetry.TelemetryServer"]
