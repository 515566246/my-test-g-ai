package com.green.cloud.ai.api.dto.req.ai;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Schema(description = "AI项目文件 - 批量设置请求 VO")
public class AiProjectFileBatchSetReqVO {


    @Schema(description = "批量设置列表", required = true)
    @NotEmpty(message = "设置列表不能为空")
    @Valid // 开启嵌套校验
    private List<AiProjectFileBatchSetItemReqVO> items;

    @Data
    public static class AiProjectFileBatchSetItemReqVO {
        @Schema(description = "文件ID", required = true)
        @NotNull(message = "文件ID不能为空")
        private Long id;

        @Schema(description = "分配可上传人ID")
        private Long assignedUploaderId;

        @Schema(description = "分配可上传人名字")
        private String assignedUploaderName;

        @Schema(description = "分配上传时间 (任务截止时间)")
        private LocalDateTime assignedUploadTime;

        @Schema(description = "分配可上传人公司ID")
        private Long assignedUploaderCompanyId;

        @Schema(description = "分配可上传人公司名字")
        private String assignedUploaderCompanyName;

        @Schema(description = "提前通知天数 (如：1表示截止前1天通知)", required = true, example = "1")
        @NotNull(message = "提前通知天数不能为空")
        private Integer advanceDays;
    }


}
