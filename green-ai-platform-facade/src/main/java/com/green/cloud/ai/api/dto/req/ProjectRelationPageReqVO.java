package com.green.cloud.ai.api.dto.req;

import com.green.cloud.framework.common.pojo.PageParam;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@ApiModel("项目关联关系表：用于AI项目与外部可研项目的关联绑定分页查询 Request VO")
public class ProjectRelationPageReqVO extends PageParam {

        @ApiModelProperty("主键ID")
        private Long id;

        @ApiModelProperty("AI项目主键ID")
        private Long aiProjectId;

        @ApiModelProperty("可研项目在原系统中的ID")
        private Long reportProjectId;

        @ApiModelProperty("可研项目项目编号")
        private String reportProjectCode;

        @ApiModelProperty("可研项目项目名称（冗余存储）")
        private String reportProjectName;

        @ApiModelProperty("创建源：0-智能选址自动创建，1-人工通过界面创建，2-人工关联报告识别")
        private Integer reportItemType;

        @ApiModelProperty("创建源：0-系统自动创建，1-人工关联")
        private Short createType;

}
