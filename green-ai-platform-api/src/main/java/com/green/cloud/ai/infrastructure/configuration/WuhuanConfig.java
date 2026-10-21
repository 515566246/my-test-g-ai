package com.green.cloud.ai.infrastructure.configuration;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
@Data
public class WuhuanConfig {

    @Value("${wuhuan.taskUrl}")
    private String taskUrl;

    @Value("${wuhuan.cancel}")
    private String cancel;

    @Value("${wuhuan.env}")
    private String env;


    @Value("${wuhuan.unavailable-points-notify-url:}")
    private String unavailablePointsNotifyUrl;
}
