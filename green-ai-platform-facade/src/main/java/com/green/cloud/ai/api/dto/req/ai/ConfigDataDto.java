package com.green.cloud.ai.api.dto.req.ai;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
public class ConfigDataDto {
        @Schema(description = "主键ID")
        private Long id;

        @Schema(description = "父级配置项id (0为根节点)", example = "0")
        private Long parentId;

        @Schema(description = "业务场景类型: 用于区分不同业务线(如 project_init, project_reserve)的配置隔离", example = "project_init")
        private String bizScenarioType;

        @Schema(description = "显示名称", example = "项目初始化配置")
        private String name;

        @Schema(description = "显示详细名称", example = "风电项目初始化配置")
        private String detailName;
}
