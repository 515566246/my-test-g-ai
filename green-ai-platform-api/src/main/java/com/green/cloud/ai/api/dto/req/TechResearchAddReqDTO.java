package com.green.cloud.ai.api.dto.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.List;

@Data
@ApiModel("技术能力新增请求DTO")
public class TechResearchAddReqDTO {

    @NotNull(message = "企业ID不能为空")
    @ApiModelProperty("企业ID")
    private Long companyId;

    @NotBlank(message = "项目名称不能为空")
    @ApiModelProperty("项目名称")
    private String projectName;

    @ApiModelProperty("类型（1国家重点研发计划/2省部级项目/3企业自主研发）")
    private Integer projectType;

    @ApiModelProperty("研究单位")
    private String researchUnit;

    @ApiModelProperty("科研开始时间")
    private LocalDate researchStartDate;

    @ApiModelProperty("科研结束时间")
    private LocalDate researchEndDate;

    @ApiModelProperty("结题验收意见出具时间")
    private LocalDate acceptanceOpinionDate;

    @ApiModelProperty("成果完成单位与竞配申报单位的关系")
    private String achievementRelation;

    @ApiModelProperty("取得日期")
    private LocalDate achievementDate;

    @ApiModelProperty("项目简介/备注")
    private String projectDescription;

    @ApiModelProperty("证明材料文件列表")
    private List<CompanyFileReqDTO> fileList;
}