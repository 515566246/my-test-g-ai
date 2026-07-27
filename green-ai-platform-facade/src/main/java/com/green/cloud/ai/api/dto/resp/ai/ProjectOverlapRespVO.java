package com.green.cloud.ai.api.dto.resp.ai;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(name = "ProjectOverlapRespVO", description = "项目交叉检测响应 VO")
public class ProjectOverlapRespVO {

    @Schema(description = "是否存在交叉", required = true)
    private Boolean hasOverlap;

    @Schema(description = "交叉项目列表")
    private List<OverlapItem> conflictList;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(name = "OverlapItem", description = "交叉项目详情")
    public static class OverlapItem {

        @Schema(description = "冲突项目ID", example = "1002")
        private Long conflictProjectId;

        @Schema(description = "冲突项目编号", example = "PRJ-20240101-002")
        private String conflictProjectCode;

        @Schema(description = "冲突项目名称", example = "XX风电场项目二期")
        private String conflictProjectName;
    }
}
