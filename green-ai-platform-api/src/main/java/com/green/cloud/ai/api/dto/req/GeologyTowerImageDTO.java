package com.green.cloud.ai.api.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 测风塔图片信息（一个测风塔文件可对应一张或多张图片）
 */
@Data
public class GeologyTowerImageDTO {

    @ApiModelProperty(value = "图片文件名", required = true)
    @NotBlank(message = "图片文件名不能为空")
    private String fileName;

    @ApiModelProperty(value = "图片存储路径", required = true)
    @NotBlank(message = "图片存储路径不能为空")
    private String filePath;

    @ApiModelProperty("图片后缀: jpg/png等")
    private String fileSuffix;
}
