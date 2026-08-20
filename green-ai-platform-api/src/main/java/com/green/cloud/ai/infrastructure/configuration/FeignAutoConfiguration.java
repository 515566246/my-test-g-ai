package com.green.cloud.ai.infrastructure.configuration;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * Feign 的配置项
 */
@AutoConfiguration
@EnableFeignClients(basePackages = {"com.green.cloud", "com.green.cloud.product", "com.green.cloud.report"})
public class FeignAutoConfiguration {
}
