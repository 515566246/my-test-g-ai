package com.green.cloud.ai.api.dto.req.ai;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@ApiModel("响应 Response DTO")
public class AiProjectRespDTO {

    @ApiModelProperty("主键ID")
    private Long id;

    @ApiModelProperty("项目编号")
    private String projectCode;

    @ApiModelProperty("项目类型（风电/光伏）使用英文：FD/GF")
    private String itemType;

    @ApiModelProperty("项目名称")
    private String projectName;

    @ApiModelProperty("省份编码")
    private String province;

    @ApiModelProperty("城市编码")
    private String city;

    @ApiModelProperty("区县编码")
    private String district;

    @ApiModelProperty("详细地址")
    private String address;

    @ApiModelProperty("规划容量MW")
    private BigDecimal currentProjectCapacity;

    @ApiModelProperty("资本金财务内部收益率%")
    private BigDecimal capitalFinancialRate;

    @ApiModelProperty("项目中心点经度")
    private BigDecimal longitude;

    @ApiModelProperty("项目中心点纬度")
    private BigDecimal latitude;

    @ApiModelProperty("省份名称")
    private String provinceName;

    @ApiModelProperty("城市名称")
    private String cityName;

    @ApiModelProperty("区县名称")
    private String districtName;

    @ApiModelProperty("推荐机型编号")
    private String recommendedModel;
    @ApiModelProperty("推荐机型名称")
    private String deviceModel;

    @Schema(description = "阶段", example = "PRELIMINARY_SELECTION", allowableValues = {
            "PRELIMINARY_SELECTION", "PROJECT_RESERVE", "PROJECT_INITIATION",
            "FEASIBILITY_REVIEW", "INVESTMENT_DECISION", "PROJECT_CONSTRUCTION",
            "PROJECT_OPERATION"
    })
    private String projectStage;

    @ApiModelProperty(value = "审批状态：NO_APPROVAL-未审批；APPROVED-审批通过；REJECTED-审批不通过", example = "APPROVED")
    private String approvalStatus;


    @Schema(description = "场区范围JSON")
    private List<RegionPointDTO> coordinate;

    @Schema(description = "风机点位内容JSON")
    private List<WindTurbinePointDTO> windTurbinePoints;

    @Schema(description = "升压站位置JSON")
    private List<BoosterStationLocationDTO> boosterStationLocations;

    @Schema(description = "接入站名称", example = "XX变电站")
    private String accessSubstationName;
    @Schema(description = "接入站位置JSON")
    private List<AccessSubstationPointDTO> accessSubstationPoints;

    // 使用更新后的 FileInfoDTO，包含 fileSuffix 和 fileBusinessType
    @Schema(description = "文件集合JSON")
    private List<FileInfoDTO> fileCollection;

    @ApiModelProperty("是否分配负责人(0-否 1-是)")
    private Byte isAssigned;

    @ApiModelProperty("负责人Id")
    private Integer managerId;

    @ApiModelProperty("负责人")
    private String managerName;

    @ApiModelProperty("负责人所属公司")
    private String managerCompany;

    @ApiModelProperty("是否储备(0-否 1-是)")
    private Byte isReserved;

    @ApiModelProperty("是否核查(0-否 1-是)")
    private Byte isVerified;

    @ApiModelProperty(value = "地貌特征")
    private String landformFeature;

    @ApiModelProperty(value = "地垒类型")
    private String horstType;

    @ApiModelProperty(value = "是否涉敏：1-是 0-否")
    private Byte isSensitive;

    @ApiModelProperty("核查结论")
    private String verificationConclusion;

    @ApiModelProperty("核查附件JSON")
    private List<FileInfoDTO> verificationAttachments;

    @ApiModelProperty("是否立项(0-否 1-是)")
    private Byte isEstablished;

    @ApiModelProperty("项目数据生成来源（0-智能选址 1-用户创建）")
    private Byte createFrom;

    @ApiModelProperty("是否需要重跑项目 0-不用  1-需要重跑")
    private Byte isReturnProject;

    @ApiModelProperty("备注")
    private String notes;

    @ApiModelProperty("项目储备时间")
    private LocalDateTime projectReserveTime;

    @ApiModelProperty("项目立项时间")
    private LocalDateTime projectInitiationTime;

    @ApiModelProperty("可研审查时间")
    private LocalDateTime feasibilityReviewTime;

    @ApiModelProperty("投资决策时间")
    private LocalDateTime investmentDecisionTime;

    @ApiModelProperty("项目施工时间")
    private LocalDateTime projectConstructionTime;

    @ApiModelProperty("项目投产时间")
    private LocalDateTime projectOperationTime;


    @ApiModelProperty(value = "立项审查状态：0-待审核 1-审核通过 2-审核不通过")
    private Byte initiationReviewStatus;

    @ApiModelProperty(value = "可研审查状态：0-待审核 1-审核通过 2-审核不通过")
    private Byte feasibilityReviewStatus;

    @ApiModelProperty(value = "投资决策审查状态：0-待审核 1-审核通过 2-审核不通过")
    private Byte investmentReviewStatus;
}
