FROM openjdk:8-jre-alpine
WORKDIR /app
RUN mkdir -p /app/data
COPY target/simple-mall-1.0.0.jar app.jar
EXPOSE 10011
ENTRYPOINT ["java", "-jar", "app.jar"]
