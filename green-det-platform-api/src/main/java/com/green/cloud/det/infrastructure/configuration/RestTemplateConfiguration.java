package com.green.cloud.det.infrastructure.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

/**
 * RestTemplate 配置
 *
 * @author wuxy
 * @date 2026-04-24
 */
@Configuration
public class RestTemplateConfiguration {

    @Bean
    public RestTemplate restTemplate() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        // 连接超时 10秒
        factory.setConnectTimeout(10000);
        // 读取超时 30秒
        factory.setReadTimeout(30000);
        return new RestTemplate(factory);
    }
}
