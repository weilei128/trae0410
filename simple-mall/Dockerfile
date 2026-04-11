FROM openjdk:8-jdk
WORKDIR /app
RUN mkdir -p /app/data
COPY simple-mall-1.0.0.jar app.jar
EXPOSE 10011
ENTRYPOINT ["java", "-Djava.awt.headless=true", "-jar", "app.jar"]
