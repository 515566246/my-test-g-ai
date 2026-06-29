#!/bin/bash
set -e

APP_NAME=${APP_NAME:-green-det-platform}
IMAGE_TAG=${IMAGE_TAG:-latest}
DEPLOY_DIR=${DEPLOY_DIR:-/opt/green-det-platform}
CONTAINER_PORT=${CONTAINER_PORT:-10099}
HOST_PORT=${HOST_PORT:-10099}
SPRING_PROFILE=${SPRING_PROFILE:-test}
DOCKER_NETWORK=${DOCKER_NETWORK:-}  # Docker 网络名称，需与其他微服务一致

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

    # 构建 docker run 参数
    RUN_OPTS="--name ${APP_NAME} \
        -p ${HOST_PORT}:${CONTAINER_PORT} \
        -e SPRING_PROFILES_ACTIVE=${SPRING_PROFILE} \
        -v ${DEPLOY_DIR}/logs:/app/logs \
        --restart unless-stopped"

    # 如果指定了 Docker 网络，加入该网络（解决跨网段服务调用问题）
    if [ -n "${DOCKER_NETWORK}" ]; then
        echo "[网络] 加入 Docker 网络: ${DOCKER_NETWORK}"
        # 确保网络存在
        if ! docker network inspect ${DOCKER_NETWORK} > /dev/null 2>&1; then
            echo "[网络] 创建 Docker 网络: ${DOCKER_NETWORK}"
            docker network create ${DOCKER_NETWORK}
        fi
        RUN_OPTS="${RUN_OPTS} --network ${DOCKER_NETWORK}"
    fi

    docker run -d ${RUN_OPTS} ${APP_NAME}:latest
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
        health_check || true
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
