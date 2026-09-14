package com.green.cloud.ai.api.dto.resp;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 按年度+类型分组的统计汇总VO
 */
@Data
@Schema(name = "GroupSummaryVO", description = "年度+类型分组统计")
public class GroupSummaryVO {

    @Schema(description = "年度")
    private Integer targetYear;

    @Schema(description = "类型: 1开发 2投产")
    private Integer targetType;

    @Schema(description = "确保目标合计（MW）")
    private BigDecimal ensureTargetMw = BigDecimal.ZERO;

    @Schema(description = "已完成合计（MW）")
    private BigDecimal completedMw = BigDecimal.ZERO;

    @Schema(description = "完成率（0-1，目标为空或0时为null）")
    private BigDecimal completionRate;
}
