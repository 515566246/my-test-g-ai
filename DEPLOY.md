# green-det-platform 部署文档

> 最后更新：2026-05-19

---

## 目录

1. [项目概览](#1-项目概览)
2. [技术栈 & 运行时依赖](#2-技术栈--运行时依赖)
3. [环境清单](#3-环境清单)
4. [分支与发布策略](#4-分支与发布策略)
5. [CI/CD 流水线详解](#5-cicd-流水线详解)
6. [Dockerfile 说明](#6-dockerfile-说明)
7. [各环境配置差异](#7-各环境配置差异)
8. [服务器端部署脚本](#8-服务器端部署脚本)
9. [GitLab Variables 必填项](#9-gitlab-variables-必填项)
10. [飞书通知](#10-飞书通知)
11. [常用运维命令](#11-常用运维命令)
12. [故障排查](#12-故障排查)
13. [快速复用指南（部署其他 Java 项目）](#13-快速复用指南部署其他-java-项目)

---

## 1. 项目概览

| 项目 | 值 |
|---|---|
| 项目名 | green-det-platform |
| 描述 | 数字工程孪生风力发电建设管理平台 |
| 主模块 | green-det-platform-api（可运行 JAR）|
| Java 版本 | 17（Eclipse Temurin JRE） |
| 对外端口 | **10099** |
| 应用内部端口 | 10099 |

---

## 2. 技术栈 & 运行时依赖

| 组件 | 版本 / 说明 |
|---|---|
| Java | 17（JRE，Temurin Jammy） |
| Spring Boot | 通过 green-dependencies:1.1.0 管理 |
| MyBatis-Plus | 通过 green-framework:2.0.0 管理 |
| MySQL | 测试：47.94.242.53:3306 / 生产：192.168.0.65:3306 |
| Redis | 测试：47.94.242.53:6379 / 生产：192.168.0.33:6379 |
| 文件存储 | 阿里云 OSS（oss-cn-beijing）+ RustFS（云南本地） |
| SFTP（云南本地） | 124.193.179.242:22022 |
| 逆向算法服务 | http://124.193.179.242:8000 |
| Maven 私有仓库 | https://nexus.enableai.cn/repository/whln/ |

---

## 3. 环境清单

| 环境 | 服务器 IP | 数据库 | Redis | Spring Profile |
|---|---|---|---|---|
| 测试（test） | 47.94.242.53 | 47.94.242.53:3306 / `wh_det` | 47.94.242.53:6379 | `test` |
| 生产（prod） | 123.57.69.168 | 192.168.0.65:3306 / `wuhuan_green` | 192.168.0.33:6379 | `prod` |

> 本地开发使用 `dev` / `local` profile，不走 CI/CD。

---

## 4. 分支与发布策略

```
feature/* ──► test 分支 ──► 自动触发 CI ──► 自动部署测试服务器
                                               │
                                               ▼ 测试通过
                               test ──► main 分支 ──► CI 打包 ──► 手动确认 ──► 部署生产
```

| 分支 | 触发方式 | 目标环境 |
|---|---|---|
| `test` | push 自动触发 | 测试服务器 47.94.242.53 |
| `main` | push 触发打包，**手动点击**部署 | 生产服务器 123.57.69.168 |

---

## 5. CI/CD 流水线详解

流水线共 3 个 Stage：

```
maven-build  ──►  deploy-test（仅 test 分支）
             ──►  deploy-prod（仅 main 分支，manual）
```

### Stage 1：maven-build

| 项目 | 值 |
|---|---|
| 镜像 | `maven:3.9-eclipse-temurin-17` |
| 命令 | `mvn clean package -DskipTests -B --no-transfer-progress` |
| 私服认证 | 动态写入 `~/.m2/settings.xml`（releases/snapshots 各一套账号） |
| 产物 | `target/*.jar`，保留 30 分钟 |
| Maven 本地缓存 | `.m2/repository/`，按 `项目路径-分支` 做 key |

### Stage 2：deploy-test（test 分支自动执行）

1. 安装 `sshpass`、`openssh-client`、`curl`
2. **上传 JAR + Dockerfile 到服务器**：使用 `scp` 直接传输
3. SSH 登录测试服务器（`47.94.242.53`）
4. 远程执行 `${DEPLOY_DIR}/green-det-platform.sh build-and-deploy`
   - 脚本读取环境变量 → `docker build` → `docker run`
5. 发送飞书通知

### Stage 3：deploy-prod（main 分支，手动触发）

流程与 deploy-test 完全相同，目标切换为生产服务器（`123.57.69.168`），`SPRING_PROFILE=prod`。

---

## 6. Dockerfile 说明

```dockerfile
FROM eclipse-temurin:17-jre-jammy

ENV TZ=Asia/Shanghai
RUN ln -snf /usr/share/zoneinfo/${TZ} /etc/localtime && echo ${TZ} > /etc/timezone

# 创建非 root 运行用户
RUN groupadd -r appgroup && useradd -r -g appgroup appuser

WORKDIR /app

# ⚠️ 拷贝构建产物（jar 名需与 CI 中一致）
COPY green-det-platform-api.jar app.jar

# 预先创建日志目录
RUN mkdir -p logs/info logs/warn logs/error && chown -R appuser:appgroup /app

USER appuser

# JVM 启动参数
ENV JAVA_OPTS="-Xms256m -Xmx512m -XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0 -Djava.security.egd=file:/dev/./urandom -Dfile.encoding=UTF-8 -Duser.timezone=Asia/Shanghai"

EXPOSE 10099

ENTRYPOINT ["sh", "-c", "java ${JAVA_OPTS} -jar /app/app.jar"]
```

> **注意**：
> - `COPY green-det-platform-api.jar app.jar` 中的源文件名需与 Maven 打包产物一致
> - `EXPOSE` 仅为文档用途，实际端口由 `-p HOST_PORT:CONTAINER_PORT` 映射决定

---

## 7. 各环境配置差异

### application.yml（公共）

| 配置项 | 值 |
|---|---|
| 文件上传单个限制 | 16MB |
| 文件上传总限制 | 32MB |
| Cache 类型 | Redis，TTL = 1h |
| 逆向算法 API | http://124.193.179.242:8000 |
| RustFS URL | https://rustfs.wh-ge.com |
| RustFS Bucket | yunnan / yunnan-public |

### application-test.yml

| 配置项 | 值 |
|---|---|
| MySQL | 47.94.242.53:3306 / `wh_det` / `whln` |
| Redis | 47.94.242.53:6379 / db=0 |
| SFTP | 124.193.179.242:22022 / root |

### application-prod.yml

| 配置项 | 值 |
|---|---|
| MySQL | 192.168.0.65:3306 / `wuhuan_green` / `whln` |
| Redis | 192.168.0.33:6379 / db=0 |
| SFTP | 124.193.179.242:22022 / root |

---

## 8. 服务器端部署脚本

该脚本位于服务器 `${DEPLOY_DIR}/green-det-platform.sh`，由 CI 通过 SSH 远程调用。

```bash
#!/bin/bash
set -e

APP_NAME=${APP_NAME:-green-det-platform}
IMAGE_TAG=${IMAGE_TAG:-latest}
DEPLOY_DIR=${DEPLOY_DIR:-/opt/green-det-platform}
CONTAINER_PORT=${CONTAINER_PORT:-10099}
HOST_PORT=${HOST_PORT:-10099}
SPRING_PROFILE=${SPRING_PROFILE:-test}

build_image() {
    echo "[构建] Docker 镜像: ${APP_NAME}:${IMAGE_TAG}"
    docker build -t ${APP_NAME}:${IMAGE_TAG} ${DEPLOY_DIR}
    docker tag ${APP_NAME}:${IMAGE_TAG} ${APP_NAME}:latest
    echo "[构建完成]"
}

stop_container() {
    echo "[停止] 旧容器..."
    docker stop ${APP_NAME} 2>/dev/null || true
    docker rm ${APP_NAME} 2>/dev/null || true
}

start_container() {
    echo "[启动] 新容器..."
    # 关键：提前创建日志目录并开放写权限（容器内 appuser 需要可写）
    mkdir -p ${DEPLOY_DIR}/logs/{info,warn,error}
    chmod -R 777 ${DEPLOY_DIR}/logs
    docker run -d \
        --name ${APP_NAME} \
        -p ${HOST_PORT}:${CONTAINER_PORT} \
        -e SPRING_PROFILES_ACTIVE=${SPRING_PROFILE} \
        -v ${DEPLOY_DIR}/logs:/app/logs \
        --restart unless-stopped \
        ${APP_NAME}:latest
    echo "[启动完成]"
}

health_check() {
    echo "[健康检查] 等待服务启动..."
    sleep 10
    for i in {1..30}; do
        if curl -s http://localhost:${HOST_PORT}/actuator/health > /dev/null 2>&1; then
            echo "[成功] 服务已就绪"
            return 0
        fi
        sleep 2
    done
    echo "[警告] 健康检查超时"
    return 1
}

case "$1" in
    build-and-deploy)
        build_image
        stop_container
        start_container
        health_check
        ;;
    start)
        start_container
        ;;
    stop)
        stop_container
        ;;
    restart)
        stop_container
        start_container
        ;;
    *)
        echo "用法: $0 {build-and-deploy|start|stop|restart}"
        exit 1
        ;;
esac
```

---

## 9. GitLab Variables 必填项

在 **GitLab → 项目 → Settings → CI/CD → Variables** 中配置：

| 变量名 | 说明 | 是否加密 |
|---|---|---|
| `SSH_USER` | SSH 登录用户名（通常为 root） | 否 |
| `SSH_PASSWORD` | SSH 登录密码 | **是（Masked）** |

> ⚠️ **安全建议**：CI 文件中 OSS AK/SK 已明文写入，建议迁移至 GitLab Variables 并设为 Masked。

---

## 10. 飞书通知

两个 Stage 的 `after_script` 均会向飞书机器人发送卡片消息。

| 配置项 | 值 |
|---|---|
| Webhook URL | https://open.feishu.cn/open-apis/bot/v2/hook/1523e639-db94-48a5-a248-0299f96f4f06 |
| 成功模板 | 绿色卡片 ✅ |
| 失败模板 | 红色卡片 ❌ |
| 卡片内容 | 任务名称、Pipeline ID、构建状态、耗时、执行者、分支、变更记录链接、控制台链接 |

---

## 11. 常用运维命令

```bash
# 查看容器状态
docker ps -a | grep green-det-platform

# 查看容器日志（实时）
docker logs -f green-det-platform

# 查看容器日志（最近 200 行）
docker logs --tail 200 green-det-platform

# 进入容器
docker exec -it green-det-platform sh

# 手动停止服务
docker stop green-det-platform

# 手动启动服务（使用已有镜像）
docker start green-det-platform

# 查看应用日志（挂载卷）
tail -f /opt/green-det-platform/logs/*.log

# 查看镜像列表
docker images | grep green-det-platform

# 手动部署（在服务器上执行）
APP_NAME=green-det-platform IMAGE_TAG=latest SPRING_PROFILE=test \
  bash /opt/green-det-platform/green-det-platform.sh build-and-deploy
```

---

## 12. 故障排查

| 现象 | 排查思路 |
|---|---|
| CI 打包失败（依赖拉取报错） | 检查 Nexus 私服 `nexus.enableai.cn` 是否可达；`settings.xml` 账号密码是否正确 |
| SSH 连接失败 | 确认 GitLab Variables 中 `SSH_USER` / `SSH_PASSWORD` 已配置；检查服务器防火墙 22 端口 |
| SCP 上传失败 | 确认服务器目录存在磁盘空间充足；SSH 认证是否正常 |
| 容器启动后立即退出 | `docker logs green-det-platform` 查看启动异常；常见原因：DB/Redis 连不上、配置文件缺失 |
| 端口不通 | `docker ps` 确认端口映射；检查服务器安全组/防火墙端口是否开放 |
| 逆向算法接口超时 | 检查 `124.193.179.242:8000` 是否可达；算法服务是否正常运行 |

---

## 13. 快速复用指南（部署其他 Java 项目）

将 CI/CD 部署到其他 Java 项目时，需要修改以下内容：

### 13.1 `.gitlab-ci.yml` 必改项

| 配置项 | 说明 | 示例 |
|---|---|---|
| `APP_NAME` | 项目名（用于容器名、镜像名） | `my-new-project` |
| `DEPLOY_DIR` | 服务器部署目录 | `/opt/my-new-project` |
| `CONTAINER_PORT` | 容器内部端口 | `8080` |
| `HOST_PORT` | 宿主机端口（对外暴露） | `8080` |
| `OSS_BUCKET` | 阿里云 OSS Bucket 名 | `my-bucket` |
| `OSS_PREFIX` | OSS 存储路径 | `docker-images/my-new-project` |
| `TEST_HOST` | 测试服务器 IP | `192.168.1.100` |
| `PROD_HOST` | 生产服务器 IP | `192.168.1.200` |
| `jar 复制路径` | maven-build 中的 cp 命令 | `cp 模块名/target/*.jar target/` |
| `artifacts paths` | artifacts 上传路径 | `target/*.jar` |
| `SCP 上传目标` | deploy-test 中的 scp 命令 | `${模块名}-api.jar` |
| `Dockerfile COPY` | Dockerfile 中的 jar 文件名 | `COPY my-new-project.jar app.jar` |

### 13.2 `.gitlab-ci.yml` 示例改动

```yaml
# 1. 修改 variables
variables:
  APP_NAME: "my-new-project"                    # ⚠️ 改这里
  DEPLOY_DIR: "/opt/my-new-project"              # ⚠️ 改这里
  CONTAINER_PORT: "8080"                         # ⚠️ 改这里
  HOST_PORT: "8080"                             # ⚠️ 改这里
  OSS_BUCKET: "my-bucket"                       # ⚠️ 改这里
  OSS_PREFIX: "docker-images/my-new-project"    # ⚠️ 改这里
  TEST_HOST: "192.168.1.100"                    # ⚠️ 改这里
  PROD_HOST: "192.168.1.200"                    # ⚠️ 改这里

# 2. 修改 maven-build 中的 jar 复制路径
script:
  - mkdir -p target && cp my-module/target/*.jar target/   # ⚠️ 改这里

# 3. 修改 deploy-test 中的 SCP 上传
- sshpass -p "${SSH_PASSWORD}" scp ... my-module.jar ...   # ⚠️ 改这里
- sshpass -p "${SSH_PASSWORD}" scp ... Dockerfile ...
```

### 13.3 `Dockerfile` 必改项

```dockerfile
# 修改 COPY 指令中的 jar 文件名
COPY my-new-project.jar app.jar    # ⚠️ 改这里，与 Maven 打包产物一致
```

### 13.4 服务器端准备

在目标服务器上创建部署目录：

```bash
# 在测试服务器上执行
mkdir -p /opt/my-new-project
# 上传部署脚本
scp green-det-platform.sh root@192.168.1.100:/opt/my-new-project/
```

### 13.5 服务器端部署脚本复用

服务器上的 `green-det-platform.sh` 只需修改 `APP_NAME` 默认值：

```bash
#!/bin/bash
APP_NAME=${APP_NAME:-my-new-project}   # ⚠️ 改这里
# 其余代码无需修改
```

### 13.6 检查清单

部署前确认以下项目已完成：

- [ ] `.gitlab-ci.yml` 中所有 `⚠️` 标记的配置已修改
- [ ] `Dockerfile` 中 jar 文件名已修改
- [ ] 服务器部署目录已创建
- [ ] 服务器部署脚本已上传
- [ ] GitLab Variables 中 `SSH_USER` 和 `SSH_PASSWORD` 已配置
- [ ] GitLab Runner 已正确配置并可用
- [ ] 服务器 Docker 服务正常运行
- [ ] 目标端口（HOST_PORT）在服务器防火墙/安全组中已开放

---

## 附录：完整配置对照表

| 文件 | 配置项 | green-det-platform 默认值 | 复用时需修改 |
|---|---|---|---|
| .gitlab-ci.yml | APP_NAME | green-det-platform | ✅ |
| .gitlab-ci.yml | DEPLOY_DIR | /opt/green-det-platform | ✅ |
| .gitlab-ci.yml | CONTAINER_PORT | 10099 | ✅ |
| .gitlab-ci.yml | HOST_PORT | 10099 | ✅ |
| .gitlab-ci.yml | OSS_BUCKET | whln-test-private | ✅ |
| .gitlab-ci.yml | OSS_PREFIX | docker-images/${APP_NAME} | ✅ |
| .gitlab-ci.yml | TEST_HOST | 47.94.242.53 | ✅ |
| .gitlab-ci.yml | PROD_HOST | 123.57.69.168 | ✅ |
| .gitlab-ci.yml | jar 复制路径 | green-det-platform-api/target/*.jar | ✅ |
| .gitlab-ci.yml | SCP 上传文件名 | green-det-platform-api.jar | ✅ |
| Dockerfile | COPY jar 源文件名 | green-det-platform-api.jar | ✅ |
| Dockerfile | EXPOSE | 10099 | ✅ |
| 部署脚本 | APP_NAME 默认值 | green-det-platform | ✅ |
| application-*.yml | 数据库连接 | 根据环境 | ✅ |
| application-*.yml | Redis 连接 | 根据环境 | ✅ |
