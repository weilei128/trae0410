FROM registry.cn-hangzhou.aliyuncs.com/zhengqing/openjdk:17

WORKDIR /app

# 创建数据目录
RUN mkdir -p /app/data

# 复制 JAR 文件
COPY target/simple-mall-1.0.0.jar app.jar

# 设置环境变量，默认端口
ENV SERVER_PORT=10011

# 暴露端口（使用环境变量）
EXPOSE ${SERVER_PORT}

# 启动命令，使用环境变量设置端口
ENTRYPOINT ["sh", "-c", "java -Dserver.port=${SERVER_PORT} -Dcsv.data.path=/app/data -jar app.jar"]
