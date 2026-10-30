package com.green.cloud.ai.api.dto.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@ApiModel("智能评审报告关联响应VO")
public class ReviewRelationVO {

    @ApiModelProperty("主键ID")
    private Long id;

    @ApiModelProperty("陕西项目id")
    private Long aiProjectId;

    @ApiModelProperty("原报告id")
    private Long originalProjectId;

    @ApiModelProperty("智能评审项目id")
    private Long reviewProjectId;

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

    @ApiModelProperty("创建时间")
    private LocalDateTime createTime;

    @Schema(description = "可研报告url")
    private String reportUrl;

    @Schema(description = "省编码")
    private String provinceCode;

    @Schema(description = "市编码")
    private String cityCode;

    @Schema(description = "区县编码")
    private String districtCode;

    @Schema(description = "省名称")
    private String provinceName;

    @Schema(description = "市名称")
    private String cityName;

    @Schema(description = "区县名称")
    private String districtName;
}