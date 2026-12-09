FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /src
COPY . .
RUN mvn -q -B -pl soap-service -am -DskipTests package

# JDK (et non JRE) : JAX-WS publie l'endpoint via le serveur HTTP du JDK (jdk.httpserver)
FROM eclipse-temurin:17-jdk
WORKDIR /app
COPY --from=build /src/soap-service/target/classes /app/classes
COPY --from=build /src/soap-service/target/lib /app/lib
EXPOSE 8081
ENTRYPOINT ["java","-cp","/app/classes:/app/lib/*","com.msd.healthcare.soap.SoapServerApp"]
