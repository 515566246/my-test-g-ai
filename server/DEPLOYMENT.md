

# Green Det Platform 部署配置说明

## 已只路径

[//]: # (compose路径)
/opt/whln/server



## 文件说明

### 1. Dockerfile
- 位置：项目根目录
- 作用：定义 Docker 镜像构建规则
- 基础镜像：openjdk:17-jdk-slim
- 服务端口：10099

### 2. docker-compose-green-det-platform.yaml
- 位置：server/ 目录（服务器上）
- 作用：定义容器运行配置
- 镜像仓库：华为云 SWR (swr.cn-north-4.myhuaweicloud.com)
- 环境变量：SERVICE_VERSION（控制镜像版本）

### 3. Jenkinsfile
- 位置：项目根目录
- 作用：定义 CI/CD 流水线
- 触发条件：test 分支合并

## 配置步骤

### 一、Jenkins 配置

#### 1. 安装必要插件
在 Jenkins 中安装以下插件：
- Docker Pipeline
- SSH Agent Plugin
- Pipeline Utility Steps

#### 2. 配置凭据

**2.1 华为云 SWR 凭据**
- 类型：Username with password
- ID：`huawei-swr-credentials`
- 用户名：华为云账号
- 密码：华为云密码或临时访问密钥

**2.2 服务器 SSH 凭据**
- 类型：SSH Username with private key
- ID：`server-ssh-credentials`
- 用户名：服务器登录用户
- 私钥：SSH 私钥内容

#### 3. 创建 Pipeline 任务
1. 新建 Item → 选择 "Pipeline"
2. 配置 Git 仓库地址
3. Branch Specifier: `*/test`
4. Pipeline definition: "Pipeline script from SCM"
5. Script Path: `Jenkinsfile`

#### 4. 配置 Webhook（自动触发）
在 GitLab 项目中：
1. Settings → Webhooks
2. URL: `http://your-jenkins-url/generic-webhook-trigger/invoke`
3. Trigger: Push events, Branch: `test`
4. 添加 Secret Token（可选）

### 二、服务器配置

#### 1. 确认 Docker 环境
```bash
# 检查 Docker 版本
docker --version
docker-compose --version

# 检查 Docker 服务状态
systemctl status docker
```

#### 2. 登录华为云 SWR
```bash
# 首次需要登录
docker login swr.cn-north-4.myhuaweicloud.com
# 输入用户名和密码
```

#### 3. 确认 docker-compose 文件位置
确保 `docker-compose-green-det-platform.yaml` 在服务器上的路径正确，例如：
```bash
/opt/deploy/green-det-platform/docker-compose-green-det-platform.yaml
```

#### 4. 测试手动部署
```bash
cd /opt/deploy/green-det-platform

# 设置版本号
export SERVICE_VERSION=20260511000000-abc1234

# 拉取镜像
docker pull swr.cn-north-4.myhuaweicloud.com/zkhz-rmzk/whln-green-det-platform-test:${SERVICE_VERSION}

# 启动服务
SERVICE_VERSION=${SERVICE_VERSION} docker-compose -f docker-compose-green-det-platform.yaml up -d

# 查看日志
docker logs -f green-det-platform
```

### 三、修改 Jenkinsfile 配置

编辑 `Jenkinsfile`，修改以下变量为实际值：

```groovy
environment {
    // 服务器部署配置
    DEPLOY_SERVER = '你的服务器IP地址'
    DEPLOY_USER = '服务器登录用户名'
    COMPOSE_FILE_PATH = '/opt/deploy/green-det-platform/docker-compose-green-det-platform.yaml'
}
```

### 四、测试流程

#### 1. 本地测试构建
```bash
# 构建项目
mvn clean package -DskipTests

# 构建 Docker 镜像
docker build -t test-image:latest .

# 测试运行
docker run -p 10099:10099 test-image:latest
```

#### 2. 推送 test 分支触发 CI/CD
```bash
git checkout test
git push origin test
```

#### 3. 监控部署过程
- 查看 Jenkins 构建日志
- 检查服务器容器状态：`docker ps`
- 查看应用日志：`docker logs -f green-det-platform`

## 常见问题

### 1. 镜像拉取失败
- 检查华为云 SWR 登录状态
- 验证凭据是否正确
- 确认网络连接

### 2. 容器启动失败
```bash
# 查看详细日志
docker logs green-det-platform

# 检查端口占用
netstat -tlnp | grep 10099

# 检查配置文件
docker inspect green-det-platform
```

### 3. 服务无法访问
- 检查防火墙规则：`firewall-cmd --list-ports`
- 确认端口映射：`docker port green-det-platform`
- 测试本地访问：`curl http://localhost:10099/actuator/health`

## 维护操作

### 查看历史版本
```bash
docker images | grep whln-green-det-platform-test
```

### 清理旧镜像
```bash
# 保留最近3个版本，删除其他版本
docker images | grep whln-green-det-platform-test | sort -k3 -r | tail -n +4 | awk '{print $3}' | xargs docker rmi
```

### 重启服务
```bash
cd /opt/deploy/green-det-platform
docker-compose -f docker-compose-green-det-platform.yaml restart
```

### 停止服务
```bash
cd /opt/deploy/green-det-platform
docker-compose -f docker-compose-green-det-platform.yaml down
```

## 注意事项

1. **环境变量传递**：docker-compose 中使用 `${SERVICE_VERSION}` 变量，部署时必须设置
2. **镜像版本管理**：使用时间戳+Git commit 作为版本号，便于追溯
3. **端口一致性**：确保 Dockerfile、docker-compose 和应用配置中的端口一致（10099）
4. **健康检查**：建议添加健康检查机制，确保服务正常启动
5. **日志管理**：定期清理容器日志，避免磁盘空间不足
