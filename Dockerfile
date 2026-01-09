FROM eclipse-temurin:21-jdk-jammy

WORKDIR /app

COPY target/travel-agency-booking-service-1.0-SNAPSHOT.jar app.jar
EXPOSE 8084

ENTRYPOINT ["java", "-jar", "app.jar"]