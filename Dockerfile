FROM eclipse-temurin:25-jdk
#EXPOSE 8080
WORKDIR /app
ADD target/ads-cli-app-1.0.0.jar ads-cli-app.jar
ENTRYPOINT ["java", "-jar", "/app/ads-cli-app.jar"]
