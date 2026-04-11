FROM registry.cn-hangzhou.aliyuncs.com/zhengqing/openjdk:17

WORKDIR /app

RUN mkdir -p /app/data

COPY target/simple-mall-1.0.0.jar app.jar

EXPOSE 10011 10012 10013

ENTRYPOINT ["java", "-jar", "app.jar"]
