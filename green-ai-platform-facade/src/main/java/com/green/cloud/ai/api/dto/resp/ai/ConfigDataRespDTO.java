package com.green.cloud.ai.api.dto.resp.ai;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel("通用配置表响应 Response DTO")
public class ConfigDataRespDTO {

            @ApiModelProperty("主键ID")
        private Long id;

        @ApiModelProperty("父级配置项id (0为根节点)")
        private Long parentId;

        @ApiModelProperty("业务场景类型: 用于区分不同业务线(如 project_init, project_reserve)的配置隔离")
        private String bizScenarioType;

        @ApiModelProperty("显示名称")
        private String name;

        @ApiModelProperty("显示详细名称")
        private String detailName;

        @ApiModelProperty("排序号")
        private Integer sortOrder;

        @ApiModelProperty("备注")
        private String notes;

}
