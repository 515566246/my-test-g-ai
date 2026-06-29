package com.green.cloud.det.api.dto.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 道路文件信息DTO
 */
@Data
@Schema(description = "通用文件信息")
public class CommonFileDTO {

    @Schema(description = "文件路径", required = true)
    private String filePath;

    @Schema(description = "文件名称", required = true)
    private String fileName;

    @Schema(description = "文件后缀", required = true)
    private String fileSuffix;

    @Schema(description = "文件所属业务【道路中心线、土石方量、路面纵断高程海拔、关键数据、风基础图纸等、吊装平台图纸文件、平台边界数据文件】用来标记那个字段的文件", required = true)
    private String fileBusinessType;

}
