package com.green.cloud.ai.api.dto.req.report;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.Map;

/**
 * 上传解析详情编辑保存请求 VO
 */
@Data
public class ReportUploadDetailUpdateReqVO {

    /** 报告ID */
    @NotNull(message = "报告ID不能为空")
    private Long reportId;

    /** 提取后结构化 JSON（可编辑，覆盖写入 parsed_data_json） */
    private Map<String, Object> parseResultJson;

    /** 文件URL */
    private String fileUrl;

    /** 文件名称 */
    private String fileName;

    /** 备注 */
    private String remark;
}
