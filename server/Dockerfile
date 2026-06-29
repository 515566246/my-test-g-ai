FROM openjdk:17-jdk-slim

LABEL maintainer="green-det-platform"
LABEL description="Green Detection Platform API Service"

WORKDIR /app

# 复制构建好的 jar 包
COPY green-det-platform-api/target/green-det-platform-api.jar app.jar

# 创建日志目录
RUN mkdir -p /app/logs

# 暴露服务端口（根据 docker-compose 配置，实际端口是 10099）
EXPOSE 10099

# JVM 参数优化
ENV JAVA_OPTS="-Xms512m -Xmx1024m -XX:+UseG1GC -XX:MaxGCPauseMillis=200"

# 启动应用
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar --server.port=10099"]
