package com.green.cloud.ai.api.dto.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * 年度目标新增请求DTO
 */
@Data
@Schema(name = "AnnualTargetAddReqDTO", description = "年度目标新增请求")
public class AnnualTargetAddReqDTO {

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

    @Schema(description = "类型: 1开发 2投产")
    @NotNull(message = "类型不能为空")
    private Integer targetType;

    @Schema(description = "确保目标（MW）")
    private BigDecimal ensureTargetMw;

    @Schema(description = "已完成（MW）")
    private BigDecimal completedMw;
}
