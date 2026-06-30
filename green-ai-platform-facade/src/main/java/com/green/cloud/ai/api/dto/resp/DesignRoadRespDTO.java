package com.green.cloud.ai.api.dto.resp;

import com.green.cloud.ai.api.dto.req.CommonFileDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 道路设计响应DTO（主表+子表一起返回）
 */
@Data
@Schema(description = "道路设计响应")
public class DesignRoadRespDTO {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "项目ID")
    private Long projectId;

    @Schema(description = "施工图纸文件集合")
    private List<CommonFileDTO> constructionFiles;

    @Schema(description = "道路类型列表")
    private List<com.green.cloud.ai.api.dto.resp.DesignRoadTypeRespDTO> roadTypes;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;

}
