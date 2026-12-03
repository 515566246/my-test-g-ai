package com.green.cloud.ai.service.postReport.vo;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 功率曲线图生成结果。
 */
@Getter
@Setter
@Accessors(chain = true)
public class PostReportCurveChartVO {

    private String deviceCode;
    /** 图一：理论功率曲线 objectKey */
    private String image1Key;
    /** 图二：理论+实测对比曲线 objectKey */
    private String image2Key;
}