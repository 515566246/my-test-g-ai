package com.green.cloud.ai.api.dto.resp;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

@Data
@Schema(description = "参数结果表")
public class ReportParamResultDTO implements Serializable {
    /**
     * 参数名称
     */
    private String paramName;

    /**
     * 参数数据内容类型（1-普通字符 2-表格 3-图表 4-图片）
     */
    private Integer contentType;

    /**
     * 参数数据内容
     */
    private String contentData;

    /**
     * 文件objectKey
     */
    private String objectKey;

}

