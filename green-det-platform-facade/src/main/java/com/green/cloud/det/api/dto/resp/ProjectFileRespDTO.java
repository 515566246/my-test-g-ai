package com.green.cloud.det.api.dto.resp;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 项目文件响应DTO
 */
@Data
@Schema(description = "项目文件响应")
public class ProjectFileRespDTO {

    @Schema(description = "主键")
    private Long id;

    @Schema(description = "项目id")
    private Long projectId;

    @Schema(description = "文件路径")
    private String filePath;

    @Schema(description = "文件后缀")
    private String fileSuffix;

    @Schema(description = "文件名称")
    private String fileName;

    @Schema(description = "文件类型")
    private Integer fileType;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;

}
