package com.green.cloud.ai.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.green.cloud.ai.api.dto.req.ai.*;
import com.green.cloud.framework.mybatis.core.dataobject.BaseEntity;
import io.swagger.annotations.ApiModelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * <p>
 * AI项目表
 * </p>
 *
 * @author xq
 */
@Getter
@Setter
@Accessors(chain = true)
@TableName(value = "ai_project", autoResultMap = true)
@Schema(name = "AiProject", description = "AI项目实体")
public class AiProject extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "项目编号", example = "PRJ-20240101-001")
    private String projectCode;

    @Schema(description = "项目类型（风电/光伏）", example = "FD/GF")
    private String itemType;

    @Schema(description = "项目名称", example = "XX风电场项目")
    private String projectName;

    @Schema(description = "省份", example = "110")
    private String province;

    @Schema(description = "城市", example = "110")
    private String city;

    @Schema(description = "区县", example = "130")
    private String district;


    @Schema(description = "省份名称", example = "陕西省")
    private String provinceName;

    @Schema(description = "城市名称", example = "榆林市")
    private String cityName;

    @Schema(description = "区县名称", example = "榆阳区")
    private String districtName;

    @Schema(description = "详细地址", example = "榆林市榆阳区XX路XX号")
    private String address;

    @Schema(description = "规划容量MW", example = "200.00")
    private BigDecimal currentProjectCapacity;

    @Schema(description = "资本金财务内部收益率%", example = "6.5")
    private BigDecimal capitalFinancialRate;


    @Schema(description = "推荐机型", example = "WTG5000-156")
    private String recommendedModel;

    @Schema(description = "阶段", example = "PRELIMINARY_SELECTION", allowableValues = {
            "PRELIMINARY_SELECTION", "PROJECT_RESERVE", "PROJECT_INITIATION",
            "FEASIBILITY_REVIEW", "INVESTMENT_DECISION", "PROJECT_CONSTRUCTION",
            "PROJECT_OPERATION"
    })
    private String projectStage;



    @Schema(description = "项目中心点经度", example = "113.4090550")
    private BigDecimal longitude;

    @Schema(description = "项目中心点纬度", example = "36.4172120")
    private BigDecimal latitude;

    @TableField(typeHandler = JacksonTypeHandler.class)
    @Schema(description = "场区范围JSON")
    private List<RegionPointDTO> coordinate;

    @TableField(typeHandler = JacksonTypeHandler.class)
    @Schema(description = "风机点位内容JSON")
    private List<WindTurbinePointDTO> windTurbinePoints;

    @TableField(typeHandler = JacksonTypeHandler.class)
    @Schema(description = "升压站位置JSON")
    private List<BoosterStationLocationDTO> boosterStationLocations;

    @Schema(description = "接入站名称", example = "XX变电站")
    private String accessSubstationName;
    @TableField(typeHandler = JacksonTypeHandler.class)
    @Schema(description = "接入站位置JSON")
    private List<AccessSubstationPointDTO> accessSubstationPoints;

    @Schema(description = "送出工程接入方式", example = "1架空线路 2电缆铺设")
    private int sendOutType;

    // 使用更新后的 FileInfoDTO，包含 fileSuffix 和 fileBusinessType
    @TableField(typeHandler = JacksonTypeHandler.class)
    @Schema(description = "文件集合JSON")
    private List<FileInfoDTO> fileCollection;


    @Schema(description = "是否分配负责人(0-否 1-是)", example = "1")
    private Byte isAssigned;

    @Schema(description = "负责人Id", example = "1001")
    private Integer managerId;

    @Schema(description = "负责人", example = "张三")
    private String managerName;

    @Schema(description = "负责人所属公司ID", example = "123")
    private String managerCompanyId;
    @Schema(description = "负责人所属公司", example = "XX能源有限公司")
    private String managerCompany;
    @Schema(description = "分配负责人备注", example = "分配负责人备注信息")
    private String managerNote;

    @Schema(description = "是否储备(0-否 1-是)", example = "1")
    private Byte isReserved;

    @Schema(description = "项目储备时间")
    private LocalDateTime projectReserveTime;

    @Schema(description = "储备审批状态", example = "NO_APPROVAL(\"NO_APPROVAL\", \"未审批\"),\n" +
            "    APPROVED(\"APPROVED\", \"审批通过\"),\n" +
            "    REJECTED(\"REJECTED\", \"审批不通过\");")
    private String approvalStatus;

    @Schema(description = "是否核查(0-否 1-是)", example = "1")
    private Byte isVerified;

    @ApiModelProperty(value = "地貌特征")
    private String landformFeature;

    @ApiModelProperty(value = "地垒类型")
    private String horstType;

    @ApiModelProperty(value = "是否涉敏：1-是 0-否")
    private Byte isSensitive;

    @Schema(description = "核查结论", example = "通过")
    private String verificationConclusion;

    @TableField(typeHandler = JacksonTypeHandler.class)
    @Schema(description = "核查附件JSON", example = "[{\"fileName\":\"check_report.pdf\",\"fileUrl\":\"/uploads/check_report.pdf\"}]")
    private List<FileInfoDTO> verificationAttachments;

    @Schema(description = "是否立项(0-否 1-是)", example = "0")
    private Byte isEstablished;

    @Schema(description = "立项结果(0-不通过 1-通过)", example = "null")
    private Byte isEstablishedPassed;

    @TableField(typeHandler = JacksonTypeHandler.class)
    @Schema(description = "立项附件", example = "[{\"fileName\":\"check_report.pdf\",\"fileUrl\":\"/uploads/check_report.pdf\"}]")
    private List<FileInfoDTO> establishedAttachments;

    @TableField(typeHandler = JacksonTypeHandler.class)
    @Schema(description = "立项备注", example = "[{\"fileName\":\"check_report.pdf\",\"fileUrl\":\"/uploads/check_report.pdf\"}]")
    private String establishedNotes;

    @Schema(description = "项目立项时间")
    private LocalDateTime projectInitiationTime;


    @Schema(description = "是否可研审查(0-否 1-是)", example = "0")
    private Byte isFeasibilityReview;

    @Schema(description = "可研审查时间")
    private LocalDateTime feasibilityReviewTime;

    @Schema(description = "是否可投资决策(0-否 1-是)", example = "0")
    private Byte isInvestmentDecision;

    @Schema(description = "投资决策时间")
    private LocalDateTime investmentDecisionTime;

    @Schema(description = "项目施工时间")
    private LocalDateTime projectConstructionTime;

    @Schema(description = "项目投产时间")
    private LocalDateTime projectOperationTime;

    @ApiModelProperty(value = "立项审查状态：0-待审核 1-审核通过 2-审核不通过")
    private Byte initiationReviewStatus;

    @ApiModelProperty(value = "可研审查状态：0-待审核 1-审核通过 2-审核不通过")
    private Byte feasibilityReviewStatus;

    @ApiModelProperty(value = "投资决策审查状态：0-待审核 1-审核通过 2-审核不通过")
    private Byte investmentReviewStatus;


    @Schema(description = "项目数据生成来源（0-智能选址 1-用户创建）", example = "0")
    private Byte createFrom;

    @Schema(description = "是否需要重跑项目 0-不用  1-需要重跑", example = "0")
    private Byte isReturnProject;

    @Schema(description = "用户是否可见", example = "1：可见/0 不可见")
    private Byte isUserShow;

    @Schema(description = "备注", example = "项目备注信息")
    private String notes;

@Schema(description = "项目储备操作人ID")
private Long projectReserveOperatorId;
@Schema(description = "项目立项操作人ID")
private Long projectInitiationOperatorId;
@Schema(description = "可研审查操作人ID")
private Long feasibilityReviewOperatorId;
@Schema(description = "投资决策操作人ID")
private Long investmentDecisionOperatorId;
@Schema(description = "项目施工操作人ID")
private Long projectConstructionOperatorId;
@Schema(description = "项目投产操作人ID")
private Long projectOperationOperatorId;

    @Schema(description = "建设单位", example = "XX建设有限公司")
    private String constructionUnit;
    @Schema(description = "建设单位Id", example = "XX建设有限公司")
    private String constructionUnitId;

    @Schema(description = "投资单位Id", example = "XX投资有限公司")
    private String investmentUnitId;
    @Schema(description = "投资单位", example = "XX投资有限公司")
    private String investmentUnit;

    @Schema(description = "首次并网时间")
    private LocalDateTime firstGridConnectionTime;

    @Schema(description = "全容量并网日期")
    private LocalDateTime fullCapacityGridDate;

    @Schema(description = "转商业运行日期")
    private LocalDateTime commercialOperationDate;

}
