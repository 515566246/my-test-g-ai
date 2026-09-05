package com.green.cloud.ai.api.dto.req.ai;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 文件信息 DTO
 */
@Getter
@Setter
@Accessors(chain = true)
@Schema(description = "文件信息")
public class FileInfoDTO implements java.io.Serializable {

    @Schema(description = "文件ID（手动上传=前端UUID；AI生成=任务taskNo）")
    private String fileId;

    @Schema(description = "文件名称", example = "厂区.kml", required = true)
    private String fileName;

    @Schema(description = "文件路径", example = "fd/user/yunnanadmin/20260612/2065323176415027200.03 厂区.kml", required = true)
    private String filePath;

    @Schema(description = "文件后缀", example = "kml", required = true)
    private String fileSuffix;

    @Schema(description = "文件识别后内容", example = "{\"approvalUnit\": \"自然资源局\", \"dispatchNo\": \"陕自然资预〔2023〕12号\", \"obtainDate\": \"2023-09-20\", \"remark\": \"有效期一年\"}", required = false)
    private FileContent recognitionContent;

    @Schema(description = "文件业务类型", example = "可自定义", required = false)
    private String fileBusinessType;
}
