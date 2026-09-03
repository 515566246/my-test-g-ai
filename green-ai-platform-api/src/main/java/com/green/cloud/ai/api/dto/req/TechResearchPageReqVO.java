package com.green.cloud.ai.api.dto.req;

import com.green.cloud.framework.common.pojo.PageParam;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotNull;

@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel("技术能力分页查询请求DTO")
public class TechResearchPageReqVO extends PageParam {

    @ApiModelProperty("企业ID")
    @NotNull(message = "企业ID不能为空")
    private Long companyId;

    @ApiModelProperty("项目名称（模糊查询）")
    private String projectName;

    @ApiModelProperty("类型（1国家重点研发计划/2省部级项目/3企业自主研发）")
    private Integer projectType;

    @ApiModelProperty("研究单位")
    private String researchUnit;

    @ApiModelProperty("成果完成单位与竞配申报单位的关系")
    private String achievementRelation;
}