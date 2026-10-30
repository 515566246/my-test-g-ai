package com.green.cloud.ai.api.dto.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * 进度预警新增请求DTO
 */
@Data
@Schema(name = "ScheduleWarningAddReqDTO", description = "进度预警新增请求")
public class ScheduleWarningAddReqDTO {

    @Schema(description = "行政区划代码")
    @NotBlank(message = "行政区划代码不能为空")
    private String cityCode;

    @Schema(description = "行政区划名称")
    @NotBlank(message = "行政区划名称不能为空")
    private String cityName;

    @Schema(description = "区划级别: 0全国 1省 2市 3县")
    @NotNull(message = "区划级别不能为空")
    private Integer cityLevel;

    @Schema(description = "父级区划代码（全国/省级默认0）")
    private String parentCityCode;

    @Schema(description = "年度（如2026）")
    @NotNull(message = "年度不能为空")
    private Integer targetYear;

    @Schema(description = "进度预警阶段: 1储备 2立项 3可研审查 4投资决策")
    @NotNull(message = "进度预警阶段不能为空")
    private Integer warningStage;

    @Schema(description = "计划（MW）")
    private BigDecimal planMw;

    @Schema(description = "完成（MW）")
    private BigDecimal completedMw;

    @Schema(description = "滞后（MW），可为空")
    private BigDecimal lagMw;
}
