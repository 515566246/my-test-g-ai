package com.green.cloud.ai.service.postReport.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * 功率-推力对比图结果：JSON 预览模式回填 imageKey，ID 取库模式回填 deviceImages。
 */
@Getter
@Setter
@Accessors(chain = true)
@Schema(name = "PowerThrustChartResultVO", description = "功率-推力对比图结果")
public class PowerThrustChartResultVO {

    @Schema(description = "后评价ID；JSON 预览时可为空")
    private Long postReviewId;

    @Schema(description = "风机编号；仅 JSON 预览模式返回")
    private String deviceCode;

    @Schema(description = "单图 objectKey；仅 JSON 预览模式返回")
    private String imageKey;

    @Schema(description = "每台风机一张图；仅 ID 取库模式返回")
    private List<PostReportDeviceImageVO> deviceImages;
}