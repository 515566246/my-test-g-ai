pipeline {
    agent any
    
    environment {
        // 华为云 SWR 镜像仓库配置
        IMAGE_REPO = 'swr.cn-north-4.myhuaweicloud.com/zkhz-rmzk'
        IMAGE_NAME = 'whln-green-det-platform-test'
        DOCKER_REGISTRY = 'swr.cn-north-4.myhuaweicloud.com'
        
        // 服务器部署配置
        DEPLOY_SERVER = 'your-server-address'  // 替换为实际服务器地址
        DEPLOY_USER = 'your-username'          // 替换为实际用户名
        COMPOSE_FILE_PATH = '/path/to/docker-compose-green-det-platform.yaml'  // 服务器上 docker-compose 文件路径
    }
    
    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }
        
        stage('Build & Package') {
            steps {
                sh '''
                    mvn clean package -DskipTests
                '''
            }
        }
        
        stage('Build Docker Image') {
            steps {
                script {
                    // 生成版本号：使用时间戳 + Git commit 短哈希
                    def version = sh(script: "date +%Y%m%d%H%M%S", returnStdout: true).trim()
                    def gitCommit = sh(script: "git rev-parse --short HEAD", returnStdout: true).trim()
                    env.SERVICE_VERSION = "${version}-${gitCommit}"
                    
                    echo "Building image with version: ${env.SERVICE_VERSION}"
                    
                    // 构建 Docker 镜像
                    sh """
                        docker build -t ${IMAGE_REPO}/${IMAGE_NAME}:${SERVICE_VERSION} .
                    """
                }
            }
        }
        
        stage('Push to Huawei Cloud SWR') {
            steps {
                script {
                    // 登录华为云 SWR（需要提前在 Jenkins 中配置凭据）
                    withCredentials([usernamePassword(credentialsId: 'huawei-swr-credentials', usernameVariable: 'SWR_USER', passwordVariable: 'SWR_PASSWORD')]) {
                        sh """
                            echo \${SWR_PASSWORD} | docker login ${DOCKER_REGISTRY} -u \${SWR_USER} --password-stdin
                            docker push ${IMAGE_REPO}/${IMAGE_NAME}:${SERVICE_VERSION}
                            docker logout ${DOCKER_REGISTRY}
                        """
                    }
                }
            }
        }
        
        stage('Deploy to Server') {
            when {
                branch 'test'
            }
            steps {
                script {
                    // 通过 SSH 连接到服务器并执行部署
                    sshagent(['server-ssh-credentials']) {
                        sh """
                            ssh -o StrictHostKeyChecking=no ${DEPLOY_USER}@${DEPLOY_SERVER} << 'EOF'
                                cd \$(dirname ${COMPOSE_FILE_PATH})
                                
                                # 更新 docker-compose 文件中的版本号
                                export SERVICE_VERSION=${SERVICE_VERSION}
                                
                                # 拉取新镜像
                                docker pull ${IMAGE_REPO}/${IMAGE_NAME}:${SERVICE_VERSION}
                                
                                # 停止并删除旧容器
                                docker-compose -f ${COMPOSE_FILE_PATH} down || true
                                
                                # 启动新容器
                                SERVICE_VERSION=${SERVICE_VERSION} docker-compose -f ${COMPOSE_FILE_PATH} up -d
                                
                                # 清理旧镜像（保留最近3个版本）
                                docker images | grep ${IMAGE_NAME} | sort -k3 -r | tail -n +4 | awk '{print \$3}' | xargs -r docker rmi
                                
                                echo "Deployment completed successfully!"
                                echo "Service version: ${SERVICE_VERSION}"
                            EOF
                        """
                    }
                }
            }
        }
    }
    
    post {
        success {
            echo "Pipeline succeeded! Service deployed with version: ${env.SERVICE_VERSION}"
        }
        failure {
            echo "Pipeline failed! Please check the logs."
        }
    }
}
