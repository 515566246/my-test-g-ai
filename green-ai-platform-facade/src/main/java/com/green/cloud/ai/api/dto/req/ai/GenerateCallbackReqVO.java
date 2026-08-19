package com.green.cloud.ai.api.dto.req.ai;

import lombok.Data;

import java.util.List;

@Data
public class GenerateCallbackReqVO {
    private String taskId;
    private boolean isSuccess;
    private List<FileInfoDTO> fileList;
    String errorMsg;
}
