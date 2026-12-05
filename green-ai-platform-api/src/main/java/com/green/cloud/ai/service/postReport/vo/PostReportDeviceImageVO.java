package com.green.cloud.ai.service.postReport.vo;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 单台风机图表生成结果。
 */
@Getter
@Setter
@Accessors(chain = true)
public class PostReportDeviceImageVO {

    private String deviceCode;
    /** 图片 objectKey */
    private String imageKey;
}