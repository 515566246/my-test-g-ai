package com.green.cloud.ai.infrastructure.configuration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * report 服务 RPC 调用配置（yml: report.rpc.base-url，到服务根路径，不带 /rpc-api）
 */
@Component
public class ReportRpcConfig {

    @Value("${report.rpc.base-url:http://127.0.0.1:8080}")
    private String baseUrl;

    public String getBaseUrl() {
        return baseUrl;
    }
}
