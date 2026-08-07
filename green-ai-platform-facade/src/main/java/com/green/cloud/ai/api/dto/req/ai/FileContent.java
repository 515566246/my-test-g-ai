package com.green.cloud.ai.api.dto.req.ai;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

/**
 * 文件信息 DTO
 */
@Getter
@Setter
@Accessors(chain = true)
@Schema(description = "文档识别数据结构")
public class FileContent implements java.io.Serializable {

    @Schema(description = "批准单位", example = "陕西公司", required = false)
    private String approvalUnit;

    @Schema(description = "发文号", example = "123j234234ll", required = false)
    private String dispatchNo;

    @Schema(description = "取得日期", example = "", required = false)
    private LocalDateTime obtainDate;

    @Schema(description = "识别时间", example = "", required = false)
    private LocalDateTime recognizeDate;

    @Schema(description = "备注", example = "可选填写", required = false)
    private String remark;
}
