package com.green.cloud.det.api.dto.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 项目文件创建请求DTO
 */
@Data
@Schema(description = "项目文件创建请求")
public class ProjectFileCreateReqDTO {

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

}
