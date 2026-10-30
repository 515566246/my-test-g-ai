package com.green.cloud.ai.api.dto.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * 年度目标更新请求DTO
 */
@Data
@Schema(name = "AnnualTargetUpdateReqDTO", description = "年度目标更新请求")
public class AnnualTargetUpdateReqDTO {

    @Schema(description = "主键ID")
    @NotNull(message = "主键ID不能为空")
    private Long id;

    @Schema(description = "行政区划代码")
    private String cityCode;

    @Schema(description = "行政区划名称")
    private String cityName;

    @Schema(description = "区划级别: 0全国 1省 2市 3县")
    private Integer cityLevel;

    @Schema(description = "父级区划代码（全国/省级默认0）")
    private String parentCityCode;

    @Schema(description = "年度（如2026）")
    private Integer targetYear;

    @Schema(description = "类型: 1开发 2投产")
    private Integer targetType;

    @Schema(description = "确保目标（MW）")
    private BigDecimal ensureTargetMw;

    @Schema(description = "已完成（MW）")
    private BigDecimal completedMw;
}
