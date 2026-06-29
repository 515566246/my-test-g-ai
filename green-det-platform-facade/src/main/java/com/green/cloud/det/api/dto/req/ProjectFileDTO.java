package com.green.cloud.det.api.dto.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 项目文件DTO（用于创建项目时传递文件信息）
 */
@Data
@Schema(description = "项目文件信息")
public class ProjectFileDTO {

    @Schema(description = "文件路径", required = true)
    @NotBlank(message = "文件路径不能为空")
    private String filePath;

    @Schema(description = "文件后缀", required = true)
    @NotBlank(message = "文件后缀不能为空")
    private String fileSuffix;

    @Schema(description = "文件名称", required = true)
    @NotBlank(message = "文件名称不能为空")
    private String fileName;

    @Schema(description = "文件类型：1-厂区范围文件 2-风机坐标文件", required = true)
    @NotNull(message = "文件类型不能为空")
    private Integer fileType;

}