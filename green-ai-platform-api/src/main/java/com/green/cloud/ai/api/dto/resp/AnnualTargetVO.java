package com.green.cloud.ai.api.dto.resp;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 年度目标VO
 */
@Data
@Schema(name = "AnnualTargetVO", description = "年度目标响应")
public class AnnualTargetVO {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "行政区划代码")
    private String cityCode;

    @Schema(description = "行政区划名称")
    private String cityName;

    @Schema(description = "区划级别: 0全国 1省 2市 3县")
    private Integer cityLevel;

    @Schema(description = "父级区划代码")
    private String parentCityCode;

    @Schema(description = "年度")
    private Integer targetYear;

    @Schema(description = "类型: 1开发 2投产")
    private Integer targetType;

    @Schema(description = "确保目标（MW）")
    private BigDecimal ensureTargetMw;

    @Schema(description = "已完成（MW）")
    private BigDecimal completedMw;

    @Schema(description = "完成率（0-1，目标为空或0时为null）")
    private BigDecimal completionRate;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
