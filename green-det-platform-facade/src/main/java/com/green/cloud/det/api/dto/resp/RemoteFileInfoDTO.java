package com.green.cloud.det.api.dto.resp;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Date;

/**
 * 远程文件信息DTO（包含文件名和文件大小）
 */
@Data
@Schema(description = "远程文件信息")
public class RemoteFileInfoDTO {

    @Schema(description = "文件名")
    private String fileName;

    @Schema(description = "文件地址（完整路径）")
    private String filePath;

    @Schema(description = "文件大小（字节）")
    private Long fileSize;

    @Schema(description = "时间")
    private Date modifyTime;

}