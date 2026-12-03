package com.green.cloud.ai.service.postReport.vo;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 后评价全流程执行结果 / 状态摘要。
 */
@Getter
@Setter
@Accessors(chain = true)
public class PostReportExecuteResultVO {

    private Long postReviewId;
    private String processNo;
    private Boolean success;
    /** 失败时记录失败的阶段，如 "step4-中尺度文件" */
    private String failedStage;
    private String errorMsg;
    private Integer deviceCount;
    private Integer curveRowCount;
    private Long costMs;
    /** 给前端直接展示的状态文案 */
    private String statusDesc;

    private Integer chartCount;
}