FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
# Adjust jar name according to your build artifact name
COPY target/*.jar app.jar
ENTRYPOINT ["java", "-jar", "app.jar"]