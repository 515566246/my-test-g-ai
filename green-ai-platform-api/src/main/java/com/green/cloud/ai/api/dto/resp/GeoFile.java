package com.green.cloud.ai.api.dto.resp;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class GeoFile {
    @ApiModelProperty("文件名称")
    private String fileName;

    @ApiModelProperty("文件相对路径")
    private String filePath;

    @ApiModelProperty("文件后缀")
    private String fileSuffix;

    @ApiModelProperty("文件业务类型")
    private String fileBusinessType;

    @ApiModelProperty("文件下载地址(带签名，有过期时间)")
    private String url;
}
