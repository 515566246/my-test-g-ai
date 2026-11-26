package com.green.cloud.ai.api.dto.req.ai;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户手动创建AI项目-创建请求 VO
 */
@Data
@Schema(name = "AiProjectCreateReqVO", description = "用户手动创建AI项目-创建请求 VO")
public class AiProjectCreateByUserReqVO {

    @Schema(description = "项目编号", example = "PRJ-20240101-001")
    private String projectCode;

    @Schema(description = "项目类型（风电/光伏）", example = "FD/GF")
    private String itemType;

    @Schema(description = "项目名称", example = "XX风电场项目")
    private String projectName;

    @Schema(description = "省份", example = "陕西省")
    private String province;

    @Schema(description = "城市", example = "榆林市")
    private String city;

    @Schema(description = "区县", example = "榆阳区")
    private String district;

    @Schema(description = "详细地址", example = "榆林市榆阳区XX路XX号")
    private String address;

    @Schema(description = "规划容量MW", example = "200.00")
    private BigDecimal currentProjectCapacity;

    @Schema(description = "资本金财务内部收益率%", example = "6.5")
    private BigDecimal capitalFinancialRate;

    @Schema(description = "阶段", example = "PRELIMINARY_SELECTION", allowableValues = {
            "PRELIMINARY_SELECTION", "PROJECT_RESERVE", "PROJECT_INITIATION",
            "FEASIBILITY_REVIEW", "INVESTMENT_DECISION", "PROJECT_CONSTRUCTION",
            "PROJECT_OPERATION"
    })
    private String projectStage;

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

    @Schema(description = "送出工程接入方式", example = "1架空线路 2电缆铺设")
    private int sendOutType;

    @Schema(description = "文件集合JSON")
    private List<FileInfoDTO> fileCollection;

    @Schema(description = "是否需要重跑项目 0-不用  1-需要重跑", example = "1")
    private Byte isReturnProject;

    @Schema(description = "建设单位", example = "XX建设有限公司")
    private String constructionUnit;
    @Schema(description = "建设单位Id", example = "XX建设有限公司")
    private String constructionUnitId;

    @Schema(description = "投资单位Id", example = "XX投资有限公司")
    private String investmentUnitId;
    @Schema(description = "投资单位", example = "XX投资有限公司")
    private String investmentUnit;
    @Schema(description = "项目储备时间")
    private LocalDateTime projectReserveTime;
    @Schema(description = "项目立项时间")
    private LocalDateTime projectInitiationTime;
    @Schema(description = "可研审查时间")
    private LocalDateTime feasibilityReviewTime;
    @Schema(description = "投资决策时间")
    private LocalDateTime investmentDecisionTime;

    @Schema(description = "项目施工时间")
    private LocalDateTime projectConstructionTime;

    @Schema(description = "项目投产时间")
    private LocalDateTime projectOperationTime;
    @Schema(description = "首次并网时间")
    private LocalDateTime firstGridConnectionTime;

    @Schema(description = "全容量并网日期")
    private LocalDateTime fullCapacityGridDate;

    @Schema(description = "转商业运行日期")
    private LocalDateTime commercialOperationDate;

    @Schema(description = "备注", example = "项目备注信息")
    private String notes;
}
