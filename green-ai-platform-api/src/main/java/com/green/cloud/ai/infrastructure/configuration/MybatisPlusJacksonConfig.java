package com.green.cloud.ai.infrastructure.configuration;


import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.context.annotation.Configuration;

import javax.annotation.PostConstruct;

@Configuration
public class MybatisPlusJacksonConfig {

    private final ObjectMapper objectMapper;

    // 注入 Spring Boot 自动配置好的 ObjectMapper（已包含 JSR310 等 Module）
    public MybatisPlusJacksonConfig(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @PostConstruct
    public void init() {
        // 如果 Spring 的 ObjectMapper 尚未注册 JavaTimeModule，则手动注册
        objectMapper.registerModule(new JavaTimeModule());
        // 可选：禁用将日期序列化为时间戳
        // objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        // 设置给 MyBatis-Plus 的 JacksonTypeHandler，使其复用此 ObjectMapper
        JacksonTypeHandler.setObjectMapper(objectMapper);
    }
}