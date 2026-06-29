package com.green.cloud.det.api.dto.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 文件信息DTO
 */
@Data
@Schema(description = "文件信息")
public class FileDTO {

    @Schema(description = "文件路径", required = true)
    @NotBlank(message = "文件路径不能为空")
    private String filePath;

    @Schema(description = "文件名称", required = true)
    @NotBlank(message = "文件名称不能为空")
    private String fileName;

    @Schema(description = "文件后缀", required = true)
    @NotBlank(message = "文件后缀不能为空")
    private String fileSuffix;

}
