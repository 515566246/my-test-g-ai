package com.green.cloud.ai.api.dto.req.ai;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(name = "AiProjectStageUpdateReqVO", description = "项目阶段更新请求 VO")
public class AiProjectStageUpdateReqVO {
    @Schema(description = "项目ID", required = true, example = "1")
    private Long id;

    @Schema(description = "新的项目阶段", required = true,
            allowableValues = { "PRELIMINARY_SELECTION", "PROJECT_RESERVE", "PROJECT_INITIATION",
                    "FEASIBILITY_REVIEW", "INVESTMENT_DECISION",
                    "PROJECT_CONSTRUCTION", "PROJECT_OPERATION" })
    private String newStage;
}