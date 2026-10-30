package com.green.cloud.ai.api.dto.resp.ai;

import com.green.cloud.framework.common.pojo.PageParam;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@ApiModel("通用配置表分页查询 Request VO")
public class ConfigDataPageReqVO extends PageParam {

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
