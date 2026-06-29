package com.green.cloud.det.infrastructure.configuration;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * Feign 的配置项
 */
@AutoConfiguration
@EnableFeignClients(basePackages = {"com.green.cloud"})
public class FeignAutoConfiguration {
}
