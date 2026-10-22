package com.green.cloud.ai.infrastructure.configuration;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 三方报告解析配置
 *
 * application.yml 配置项示例：
 * report:
 *   parse:
 *     url: http://third-party-host/api/parse/submit
 *     callback-url: http://本服务对外地址/ai-project/report/parse/callback
 *     app-key: your-app-key
 *     app-secret: your-app-secret
 */
@Data
@Component
@ConfigurationProperties(prefix = "report.parse")
public class ReportParseConfig {

    /** 三方解析提交接口地址 */
    private String url;

    private String bucketName;

    /** 解析结果回调地址 */
    private String callbackUrl;

    /** 鉴权 appKey */
    private String appKey;

    /** 鉴权 appSecret */
    private String appSecret;
}
