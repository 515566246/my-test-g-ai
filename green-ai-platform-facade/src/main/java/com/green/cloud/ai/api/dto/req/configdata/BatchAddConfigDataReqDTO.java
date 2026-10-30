package com.green.cloud.ai.api.dto.req.configdata;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "批量添加通用配置表请求DTO")
public class BatchAddConfigDataReqDTO {

    @Schema(description = "适用阶段列表 (父节点)", required = true)
    private List<StageItemDTO> stageList;

    @Schema(description = "类型名称列表 (要添加的子节点)", required = true)
    private List<TypeItemDTO> typeList;

    @Schema(description = "备注")
    private String notes;
}