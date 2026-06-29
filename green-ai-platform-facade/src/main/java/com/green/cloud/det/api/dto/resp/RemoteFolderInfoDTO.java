package com.green.cloud.ai.api.dto.resp;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 远程文件夹信息DTO
 * <p>
 * 表示一个大类下的一个业务类型对应的文件夹信息
 */
@Data
@Schema(description = "远程文件夹信息")
public class RemoteFolderInfoDTO {

    @Schema(description = "所属大类（原始地貌/进度数据/完工数据）")
    private String categoryName;

    @Schema(description = "业务类型名称")
    private String businessType;

    @Schema(description = "文件夹地址")
    private String folderPath;

    @Schema(description = "文件列表")
    private List<com.green.cloud.ai.api.dto.resp.RemoteFileInfoDTO> fileList;

    @Schema(description = "总文件大小（字节）")
    private Long totalFileSize;
}