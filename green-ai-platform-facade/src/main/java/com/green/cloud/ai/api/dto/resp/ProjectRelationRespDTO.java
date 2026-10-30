package com.green.cloud.ai.api.dto.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@ApiModel("项目关联关系表：用于AI项目与外部可研项目的关联绑定响应 Response DTO")
public class ProjectRelationRespDTO {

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

    @ApiModelProperty("创建的项目类型对应reporti.item_type：1-光伏，2-风电等")
    private Short reportItemType;

    @ApiModelProperty("创建源：0-智能选址自动创建，1-人工通过界面创建，2-人工关联报告识别")
    private Short createType;

    @ApiModelProperty("项目总规划装机容量")
    private BigDecimal totalProjectCapacity;

    @ApiModelProperty("本期项目装机容量")
    private BigDecimal currentProjectCapacity;

    @ApiModelProperty("资本金财务内部收益率%")
    private BigDecimal capitalFinancialRate;

    @ApiModelProperty("可研项目状态快照;9=计算完成终态")
    private String reportProjectStatus;

    @ApiModelProperty("是否定稿  0 - 未定稿 1 - 已定稿")
    private Integer isSelected;

    @ApiModelProperty("参数同步标记:0-未同步 1-已同步")
    private Integer isSynCompleted;

    @ApiModelProperty("可研计算结果参数JSON(SxProjectResultDTO)")
    private String reportParamResult;

    @ApiModelProperty("创建时间")
    private LocalDateTime createTime;

    private String reportUrl;
}
