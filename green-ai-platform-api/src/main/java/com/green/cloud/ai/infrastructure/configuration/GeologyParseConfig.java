package com.green.cloud.ai.infrastructure.configuration;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 地勘报告解析服务配置
 * <p>
 * application.yml 配置项示例：
 * geology:
 *   parse:
 *     url: http://172.16.14.71:9995
 *     bucket-name: whln-test-private
 */
@Data
@Component
@ConfigurationProperties(prefix = "geology.parse")
public class GeologyParseConfig {

    /** 解析服务基础地址 */
    private String url;
}
