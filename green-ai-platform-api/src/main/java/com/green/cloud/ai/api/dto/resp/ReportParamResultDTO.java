package com.green.cloud.ai.api.dto.resp;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

@Data
@Schema(description = "参数结果表")
public class ReportParamResultDTO implements Serializable {
    private String paramName;
    private Integer contentType;
    private String contentData;
    private String objectKey;
}

