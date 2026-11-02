package com.green.cloud.ai.api.dto.req.ai;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

/**
 * 文件信息 DTO
 * <p>
 * 字段归属标记说明：
 * 1、【通用字段】：贷款意向 / 用地预审 / 水保批复 / 环保批复 / 接入批复 文件均使用；
 * 2、【XX文件专用】：仅该类型文件识别时使用。
 */
@Getter
@Setter
@Accessors(chain = true)
@Schema(description = "文档识别数据结构")
public class FileContent implements java.io.Serializable {

    // ==================== 通用字段（所有文件类型均使用） ====================
    @Schema(description = "固定文件标题【通用字段：贷款意向/用地预审/水保批复/环保批复/接入批复均使用】[例如:环保批复.pdf]",
            example = "文件标题", required = false)
    private String fixedFileTitle;
    /** 文件类型：通用字段，六类文件均使用 */
    @Schema(description = "文件类型【通用字段：贷款意向/用地预审/水保批复/环保批复/接入批复均使用】",
            example = "接入批复文件", required = false)
    private String fileType;

    /** 批准单位：通用字段，六类文件均使用 */
    @Schema(description = "批准单位【通用字段：贷款意向/用地预审/水保批复/环保批复/接入批复均使用】",
            example = "陕西公司", required = false)
    private String approvalUnit;

    /** 发文号：通用字段，六类文件均使用 */
    @Schema(description = "发文号【通用字段：贷款意向/用地预审/水保批复/环保批复/接入批复均使用】",
            example = "123j234234ll", required = false)
    private String dispatchNo;

    /** 取得日期：通用字段，六类文件均使用 */
    @Schema(description = "取得日期【通用字段：贷款意向/用地预审/水保批复/环保批复/接入批复均使用】",
            example = "", required = false)
    private LocalDateTime obtainDate;

    // ==================== 贷款意向文件专用字段 ====================

    /** 贷款利率：仅【贷款意向文件】使用 */
    @Schema(description = "贷款利率【贷款意向文件专用】", example = "4.35%", required = false)
    private String loanRate;

    // ==================== 用地预审文件专用字段 ====================

    /** 用地控制：仅【用地预审文件】使用 */
    @Schema(description = "用地控制【用地预审文件专用】", example = "不占用永久基本农田", required = false)
    private String landControl;

    // ==================== 水保批复文件专用字段 ====================

    /** 水保投资：仅【水保批复文件】使用 */
    @Schema(description = "水保投资【水保批复文件专用】", example = "120.50万元", required = false)
    private String waterConservationInvestment;

    /** 水土保持补偿费：仅【水保批复文件】使用 */
    @Schema(description = "水土保持补偿费【水保批复文件专用】", example = "3.20万元", required = false)
    private String soilWaterConservationFee;

    // ==================== 环保批复文件专用字段 ====================

    /** 环保投资：仅【环保批复文件】使用 */
    @Schema(description = "环保投资【环保批复文件专用】", example = "500.00万元", required = false)
    private String environmentalProtectionInvestment;

    // ==================== 接入批复文件专用字段 ====================

    /** 接入方案：仅【接入批复文件】使用 */
    @Schema(description = "接入方案【接入批复文件专用】", example = "接入110kVXX变电站", required = false)
    private String accessScheme;

    /** 接入站名称：仅【接入批复文件】使用 */
    @Schema(description = "接入站名称【接入批复文件专用】", example = "110kVXX变电站", required = false)
    private String accessStationName;

    /** 接入位置：仅【接入批复文件】使用 */
    @Schema(description = "接入批复投资【接入批复文件专用】", example = "500.00万元", required = false)
    private String accessApprovalInvestment;

    @Schema(description = "接入位置【接入批复文件专用】", example = "XX市XX区XX镇", required = false)
    private String accessLocation;

    /** 送出回路数：仅【接入批复文件】使用 */
    @Schema(description = "送出回路数【接入批复文件专用】", example = "1回", required = false)
    private String outletCircuitCount;

    /** 接入距离：仅【接入批复文件】使用 */
    @Schema(description = "接入距离【接入批复文件专用】", example = "5.6km", required = false)
    private String accessDistance;

    /** 送出导线截面：仅【接入批复文件】使用 */
    @Schema(description = "送出导线截面【接入批复文件专用】", example = "LGJ-240/30", required = false)
    private String outletConductorSection;

    /** 接入间隔说明：仅【接入批复文件】使用 */
    @Schema(description = "接入间隔说明【接入批复文件专用】", example = "占用110kV出线间隔1个", required = false)
    private String accessIntervalDescription;

    /** 主变容量：仅【接入批复文件】使用 */
    @Schema(description = "主变容量【接入批复文件专用】", example = "50MVA", required = false)
    private String mainTransformerCapacity;

    /** 主变接线方式：仅【接入批复文件】使用 */
    @Schema(description = "主变接线方式【接入批复文件专用】", example = "YNd11", required = false)
    private String mainTransformerWiringMode;

    /** SVG容量：仅【接入批复文件】使用 */
    @Schema(description = "SVG容量【接入批复文件专用】", example = "±10Mvar", required = false)
    private String svgCapacity;

    /** 核准容量：仅【核准批复】使用 */
    @Schema(description = "核准容量【核准批复】", example = "50WMW", required = false)
    private String approvedCapacity;

    // ==================== 原有字段 ====================

    @Schema(description = "识别时间", example = "", required = false)
    private LocalDateTime recognizeDate;

    @Schema(description = "备注", example = "可选填写", required = false)
    private String remark;
}
