package com.green.cloud.ai.api.dto.req.configdata;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "批量添加结果")
public class BatchAddResult {

    @Schema(description = "是否全部成功")
    private Boolean success;

    @Schema(description = "成功添加的数量")
    private Integer successCount;

    @Schema(description = "失败的原因列表")
    private List<ValidationError> errors;

    @Data
    @Schema(description = "校验错误信息")
    public static class ValidationError {
        @Schema(description = "适用阶段名称")
        private String stageName;

        @Schema(description = "类型名称")
        private String typeName;

        @Schema(description = "错误信息")
        private String message;
    }
}
