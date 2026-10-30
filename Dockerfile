# =============================================================================
# green-ai-platform Dockerfile — 多阶段构建
#
# Maven 编译在 Docker 内完成，不依赖 CI runner 挂载源码。
# CI 会在 docker build 前在项目根目录生成 settings.xml。
# =============================================================================

# ---- 构建阶段 ----
FROM maven:3.9-eclipse-temurin-17 AS builder

WORKDIR /build

# 先 COPY settings.xml + pom.xml（利用 Docker 层缓存）
COPY settings.xml /root/.m2/settings.xml
COPY pom.xml .
# 复制你的子模块 pom.xml，根据你的项目结构调整
COPY green-ai-platform-api/pom.xml green-ai-platform-api/
COPY green-ai-platform-facade/pom.xml green-ai-platform-facade/

# COPY 全部源码
COPY . .

# 编译打包
# 注意：这里假设最终可执行的 JAR 包在 green-ai-platform-api 模块的 target 目录下
# 如果你的启动类在 facade 或其他模块，请调整路径和 Maven 命令
RUN --mount=type=cache,target=/root/.m2/repository \
    mvn -B clean package -DskipTests

# ---- 运行阶段 ----
FROM eclipse-temurin:17-jre-jammy

ENV TZ=Asia/Shanghai
RUN ln -snf /usr/share/zoneinfo/${TZ} /etc/localtime && echo ${TZ} > /etc/timezone

RUN groupadd -r appgroup && useradd -r -g appgroup appuser

WORKDIR /app

# 从构建阶段复制编译好的 JAR 包
# 路径必须与你的项目结构匹配，这里假设启动 JAR 在 api 模块下
COPY --from=builder /build/green-ai-platform-api/target/*.jar app.jar

# 创建日志目录并设置权限
RUN mkdir -p logs/info logs/warn logs/error /opt/app && \
    chown -R appuser:appgroup /app /opt/app

USER appuser

# JVM 参数配置
# 根据你的需求调整内存大小（-Xms, -Xmx）
ENV JAVA_OPTS="-Xms2048m -Xmx2048m -XX:+UseContainerSupport -XX:+HeapDumpOnOutOfMemoryError -XX:HeapDumpPath=/opt/app/heapdump.hprof -Djava.security.egd=file:/dev/./urandom -Dfile.encoding=UTF-8 -Duser.timezone=Asia/Shanghai -Dserver.shutdown=graceful -Dspring.lifecycle.timeout-per-shutdown-phase=30s -Drocketmq.client.logRoot=/tmp/rocketmqlogs"

# 暴露你的应用端口，根据你的 application.properties 或 application.yml 配置调整
# 参考项目是 10007，你需要确认你的项目端口
EXPOSE 10100

# 启动命令
ENTRYPOINT ["sh", "-c", "java ${JAVA_OPTS} -jar /app/app.jar"]
