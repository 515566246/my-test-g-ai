package com.green.cloud.ai.api.dto.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 吊装平台创建请求DTO
 */
@Data
@Schema(description = "吊装平台创建请求")
public class DesignHoistPlatformCreateReqDTO {

    @Schema(description = "项目ID")
    private Long projectId;

    @Schema(description = "土石方情况：ROCK-岩质 SOIL-土质")
    private String soilCondition;

    @Schema(description = "平台边界数据")
    private String hoistRange;

    @Schema(description = "土石方总量")
    private List<EarthworkVolumeItemDTO> earthworkVolumeStr;

    @Schema(description = "文件集合")
    private List<com.green.cloud.ai.api.dto.req.CommonFileDTO> hoistFiles;

}
