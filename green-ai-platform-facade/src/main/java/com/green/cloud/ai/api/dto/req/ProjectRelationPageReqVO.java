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

        @ApiModelProperty(value = "AI项目主键ID",required = true, example = "1")
        private Long aiProjectId;

        @ApiModelProperty("可研项目在原系统中的ID")
        private Long reportProjectId;

        @ApiModelProperty("可研项目项目编号")
        private String reportProjectCode;

        @ApiModelProperty("可研项目项目名称（冗余存储）")
        private String reportProjectName;

        @ApiModelProperty("创建的项目类型对应reporti.item_type 对应  com.green.cloud.product.wind.enums.project.ProjectTypeEnum 枚举" +
                " WIND_POWER_PROJECT(1, \"一键风电可研（集中式）\"), AUTO_DEVICE_POINT_PROJECT(2, \"AI找风资源\"), PROPOSAL_PROJECT(3, \"项目建议书\" ) , WIND_POWER_PROJECT_2(4, \"一键风电可研（分散式）\"), WIND_POWER_PROJECT_5(5, \"一键风电可研（基地项目）\")")
        private Integer reportItemType;

        //枚举  ProjectRelationCreateTypeEnum
        @ApiModelProperty("创建源：0-智能选址自动创建，1-人工通过界面创建，2-人工关联报告识别  (财务和概算调用前端必传 1)")
        private Short createType;

        @ApiModelProperty("报告计算完成状态 9 是计算完成 (财务和概算调用前端必传 9)")
        private Integer reportProjectStatus;;

}
