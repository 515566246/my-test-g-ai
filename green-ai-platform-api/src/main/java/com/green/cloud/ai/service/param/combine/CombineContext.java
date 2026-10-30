package com.green.cloud.ai.service.param.combine;

import com.green.cloud.ai.service.param.process.ProcessTrigger;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 组合参数上下文
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CombineContext {

    private Long reportId;

    /**
     * 报告类型（ReportTypeEnum.code）
     */
    private String reportType;

    /**
     * 来源类型（ReportSourceTypeEnum.code）
     */
    private String sourceType;

    /**
     * 触发点
     */
    private ProcessTrigger trigger;
}