package com.green.cloud.ai.api.dto.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 关键数据DTO
 */
@Data
@Schema(description = "关键数据DTO")
public class KeyDataDTO {

    @Schema(description = "基坑信息", required = true)
    @NotNull(message = "基坑信息不能为空")
    @Valid
    private com.green.cloud.ai.api.dto.req.PitInfoDTO pitInfo;

    @Schema(description = "钢筋笼信息列表", required = true)
    @NotNull(message = "钢筋笼信息不能为空")
    @Valid
    private List<com.green.cloud.ai.api.dto.req.ReinforcementCageDTO> reinforcementCageList;

}
