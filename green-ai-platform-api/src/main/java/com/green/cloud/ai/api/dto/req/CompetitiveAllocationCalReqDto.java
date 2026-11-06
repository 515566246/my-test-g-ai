package com.green.cloud.ai.api.dto.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @author: leigao
 * @Date: 2026/11/05
 * @Description:
 */
@Data
public class CompetitiveAllocationCalReqDto {

    @Schema(description = "企业id")
    @NotNull(message = "企业id不能为空")
    private Long enterpriseId ;//企业id

    @Schema(description = "可研项目id")
    @NotNull(message = "可研项目id不能为空")
    private Long fsProjectId ;//可研项目id

    @Schema(description = "资源报告id")
    @NotBlank(message = "资源报告id不能为空")
    private String resourceReportId ;//资源报告id

    @Schema(description = "资源报告名称")
    @NotBlank(message = "资源报告名称不能为空")
    private String resourceReportName ;//资源报告名称

    @Schema(description = "陕西项目id")
    @NotNull(message = "陕西项目id不能为空")
    private Long aiProjectId ;//陕西项目id

    @Schema(description = "合同发票")
    @NotBlank(message = "合同发票不能为空")
    private String contractObj ;//合同发票

    @Schema(description = "申报级别")
    @NotBlank(message = "申报级别不能为空")
    private String declarationLevel ;//申报级别

    @Schema(description = "企业名称")
    @NotBlank(message = "企业名称不能为空")
    private String enterpriseName ;//企业名称

    @Schema(description = "申报承诺书url")
    private String declarationCommitmentUrl ;//申报承诺书url

    @Schema(description = "总资产得分")
    private String totalAssetsScore ;//总资产得分

    @Schema(description = "净资产得分")
    private String netAssetsScore ;//净资产得分

    @Schema(description = "业绩得分")
    private String performanceScore ;//业绩得分

    @Schema(description = "地方政府得分")
    private String localGovernmentScore ;//地方政府得分

    @Schema(description = "自然资源部门得分")
    private String naturalResourcesDeptScore ;//自然资源部门得分

    @Schema(description = "林业部门得分")
    private String forestryDeptScore ;//林业部门得分

    @Schema(description = "环保部门得分")
    private String environmentalDeptScore ;//环保部门得分

    @Schema(description = "其他部门得分")
    private String otherDeptScore ;//其他部门得分

    @Schema(description = "电网接入合理性得分")
    private String gridAccessRationalityScore ;//电网接入合理性得分

    @Schema(description = "项目技术方案得分")
    private String projectTechnicalSchemeScore ;//项目技术方案得分

    @Schema(description = "技术设备先进性得分")
    private String technicalEquipmentAdvancementScore ;//技术设备先进性得分

    @Schema(description = "测风塔数据得分")
    private String windTowerDataScore ;//测风塔数据得分

    @Schema(description = "项目推进情况得分")
    private String projectProgressScore ;//项目推进情况得分

    // ==================== 竞争配置自评分（内容描述，传值则覆盖系统生成内容） ====================

    @Schema(description = "总资产描述")
    private String totalAssetsDesc ;//总资产描述

    @Schema(description = "净资产描述")
    private String netAssetsDesc ;//净资产描述

    @Schema(description = "电网接入合理性描述")
    private String gridAccessRationalityDesc ;//电网接入合理性描述

    @Schema(description = "项目技术方案")
    private String techPlan ;//项目技术方案

    @Schema(description = "测风塔数据或光伏土地租赁")
    private String windOrLand ;//测风塔数据或光伏土地租赁

    @Schema(description = "技术设备先进性")
    private String techAdv ;//技术设备先进性

    @Schema(description = "项目推进情况")
    private String projStatus ;//项目推进情况
}
