package com.green.cloud.det.api.dto.resp;

import com.green.cloud.det.api.dto.req.CommonFileDTO;
import com.green.cloud.det.api.dto.req.EarthworkVolumeItemDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 吊装平台响应DTO
 */
@Data
@Schema(description = "吊装平台响应")
public class DesignHoistPlatformRespDTO {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "项目ID")
    private Long projectId;

    @Schema(description = "土石方情况")
    private String soilCondition;

    @Schema(description = "平台边界数据")
    private String hoistRange;

    @Schema(description = "土石方总量")
    private List<EarthworkVolumeItemDTO> earthworkVolumeStr;

    @Schema(description = "文件集合")
    private List<CommonFileDTO> hoistFiles;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;

}
