package com.green.cloud.ai.api.dto.req.ai;

import com.green.cloud.framework.common.pojo.PageParam;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@ApiModel("分页查询 Request VO")
public class AiProjectPageReqVO extends PageParam {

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

    @ApiModelProperty("阶段")
    private String projectStage;

    @ApiModelProperty(value = "审批状态：NO_APPROVAL-未审批；APPROVED-审批通过；REJECTED-审批不通过", example = "APPROVED")
    private String approvalStatus;

    //@ApiModelProperty("场区范围JSON，示例：[{"regionCode":1,"longitude":"113.409055","latitude":"36.417212"},{"regionCode":1,"longitude":"113.542849","latitude":"36.417799"},{"regionCode":1,"longitude":"113.542320","latitude":"36.507913"},{"regionCode":1,"longitude":"113.408371","latitude":"36.507324"}]")
    @ApiModelProperty("场区范围JSON，示例：[{'regionCode':1,'longitude':'113.409055','latitude':'36.417212'},{'regionCode':1,'longitude':'113.542849','latitude':'36.417799'},{'regionCode':1,'longitude':'113.542320','latitude':'36.507913'},{'regionCode':1,'longitude':'113.408371','latitude':'36.507324'}]")
    private String coordinate;


    //@ApiModelProperty("风机点位内容JSON 示例：[{"longitude":113.45254898,"latitude":36.41923635},{"longitude":113.45628262,"latitude":36.43151644},{"longitude":113.45409125,"latitude":36.42256662},{"longitude":113.45853567,"latitude":36.43751765},{"longitude":113.46044809,"latitude":36.44307608},{"longitude":113.48164424,"latitude":36.41756252},{"longitude":113.48715752,"latitude":36.42495579},{"longitude":113.48882586,"latitude":36.44820044},{"longitude":113.49667937,"latitude":36.46395545},{"longitude":113.50229859,"latitude":36.48975673},{"longitude":113.5172385,"latitude":36.49507422},{"longitude":113.53008628,"latitude":36.49377183},{"longitude":113.51582766,"latitude":36.42675139},{"longitude":113.52295965,"latitude":36.4178075},{"longitude":113.53025794,"latitude":36.41995723},{"longitude":113.51131618,"latitude":36.44547324}]")
    @ApiModelProperty("风机点位内容JSON 示例：[{'longitude':113.45254898,'latitude':36.41923635},{'longitude':113.45628262,'latitude':36.43151644},{'longitude':113.45409125,'latitude':36.42256662},{'longitude':113.45853567,'latitude':36.43751765},{'longitude':113.46044809,'latitude':36.44307608},{'longitude':113.48164424,'latitude':36.41756252},{'longitude':113.48715752,'latitude':36.42495579},{'longitude':113.48882586,'latitude':36.44820044},{'longitude':113.49667937,'latitude':36.46395545},{'longitude':113.50229859,'latitude':36.48975673},{'longitude':113.5172385,'latitude':36.49507422},{'longitude':113.53008628,'latitude':36.49377183},{'longitude':113.51582766,'latitude':36.42675139},{'longitude':113.52295965,'latitude':36.4178075},{'longitude':113.53025794,'latitude':36.41995723},{'longitude':113.51131618,'latitude':36.44547324}]")
    private String windTurbinePoints;

    //@ApiModelProperty("升压站位置JSON 示例：[{"lng":111,"lat":22,"isBest":1},{"lng":111,"lat":22,"isBest":0}]")
    @ApiModelProperty("升压站位置JSON 示例：[{'lng':111,'lat':22,'isBest':1},{'lng':111,'lat':22,'isBest':0}]")
    private Object boosterStationLocations;

    @ApiModelProperty("接入站名称")
    private String accessSubstationName;

    @ApiModelProperty("接入站位置JSON 示例：[116.5467,33.162561]")
    private Object accessSubstationPoints;

    @ApiModelProperty("文件集合JSON")
    private Object fileCollection;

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

    @ApiModelProperty("核查结论")
    private String verificationConclusion;

    @ApiModelProperty("核查附件JSON")
    private Object verificationAttachments;

    @ApiModelProperty("是否立项(0-否 1-是)")
    private Byte isEstablished;

    @ApiModelProperty("项目数据生成来源（0-智能选址 1-用户创建）")
    private Byte createFrom;

    @ApiModelProperty("是否需要重跑项目 0-不用  1-需要重跑")
    private Byte isReturnProject;

    @ApiModelProperty("备注")
    private String notes;

    @ApiModelProperty("创建时间开始")
    private LocalDateTime createTimeStart;
    @ApiModelProperty("创建时间结束")
    private LocalDateTime createTimeEnd;

    @ApiModelProperty("容量排序方式：asc-升序, desc-降序")
    private String capacitySort;

    @ApiModelProperty("收益率排序方式：asc-升序, desc-降序")
    private String rateSort;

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


    @Schema(description = "建设单位", example = "XX建设有限公司")
    private String constructionUnit;
    @Schema(description = "建设单位Id", example = "XX建设有限公司")
    private String constructionUnitId;

    @Schema(description = "投资单位Id", example = "XX投资有限公司")
    private String investmentUnitId;
    @Schema(description = "投资单位", example = "XX投资有限公司")
    private String investmentUnit;

    @ApiModelProperty("首次并网时间")
    private LocalDateTime firstGridConnectionTime;

    @ApiModelProperty("全容量并网日期")
    private LocalDateTime fullCapacityGridDate;

    @ApiModelProperty("转商业运行日期")
    private LocalDateTime commercialOperationDate;

}
