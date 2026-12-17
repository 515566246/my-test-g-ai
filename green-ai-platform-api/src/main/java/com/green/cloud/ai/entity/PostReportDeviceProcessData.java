package com.green.cloud.ai.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.green.cloud.framework.mybatis.core.dataobject.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 后评价-风机过程数据（每台风机一条）。
 * <p>通过 (post_review_id, post_review_device_id) 唯一确定一条活跃记录。
 * <p>中尺度字段冗余存每行：任一行 meso_generate_status=2 即表示该后评价已生成过中尺度文件，
 * 后续阶段直接复用，不再触发接口。
 */
@Getter
@Setter
@Accessors(chain = true)
@TableName("post_report_device_process_data")
@Schema(name = "PostReportDeviceProcessData", description = "后评价-风机过程数据")
public class PostReportDeviceProcessData extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "后评价ID")
    private Long postReviewId;

    @Schema(description = "风机设备ID（post_review_device.id）")
    private Long postReviewDeviceId;

    @Schema(description = "风机编号（SCADA/上传xls中的原文，如 002#）")
    private String deviceCode;

    @Schema(description = "机型（SCADA中的风机类型）")
    private String deviceType;

    @Schema(description = "用户选择的机型编码（post_review.device_code）")
    private String modelDeviceCode;

    @Schema(description = "功率曲线点数")
    private Integer curvePointCount;

    @Schema(description = "该风机SCADA完整年起始（含）")
    private LocalDateTime scadaYearStart;

    @Schema(description = "该风机SCADA完整年结束（含）")
    private LocalDateTime scadaYearEnd;

    @Schema(description = "完整年内清洗后数据条数")
    private Integer scadaDataCount;

    @Schema(description = "完整年平均风速(m/s)")
    private BigDecimal scadaAvgWindSpeed;

    @Schema(description = "中尺度同期(与SCADA同时间段)平均风速(m/s)")
    private BigDecimal mesoscaleSamePeriodAvgWindSpeed;

    @Schema(description = "SCADA间隔时长(分钟)")
    private Integer intervalMinutes;

    @Schema(description = "间隔数=60/intervalMinutes")
    private Integer intervalCount;

    @Schema(description = "中尺度生成状态：0未生成 1生成中 2成功 3失败")
    private Integer mesoGenerateStatus;

    @Schema(description = "中尺度接口调用完成时间")
    private LocalDateTime mesoGenerateTime;

    @Schema(description = "中尺度请求点位数组JSON")
    private String mesoReqPointsJson;

    @Schema(description = "中尺度请求点位数量")
    private Integer mesoReqPointCount;

    @Schema(description = "中尺度点位经度")
    private BigDecimal mesoLongitude;

    @Schema(description = "中尺度点位纬度")
    private BigDecimal mesoLatitude;

    @Schema(description = "中尺度文件 objectKey")
    private String mesoObjectKey;

    @Schema(description = "中尺度文件 publicObjectKey")
    private String mesoPublicObjectKey;

    @Schema(description = "中尺度类型（1-原始年 2-典型年）")
    private Integer mesoType;

    @Schema(description = "中尺度文件原始数据起始")
    private LocalDateTime mesoOriginStartTime;

    @Schema(description = "中尺度文件原始数据结束")
    private LocalDateTime mesoOriginEndTime;

    @Schema(description = "近20年截取起始")
    private LocalDateTime mesoSliceStart;

    @Schema(description = "近20年截取结束")
    private LocalDateTime mesoSliceEnd;

    @Schema(description = "中尺度文件有效数据点数")
    private Integer mesoDataPointCount;

    @Schema(description = "中尺度近20年平均风速(m/s，全场唯一)")
    private BigDecimal mesoAvgWindSpeed20y;

    @Schema(description = "偏差比例=(scada_avg - meso_20y)/meso_20y")
    private BigDecimal deviationRatio;

    @Schema(description = "风年类型：平风年/大风年/小风年")
    private String windYearType;

    @Schema(description = "风年判定说明")
    private String windYearDesc;

    @Schema(description = "修正系数：平风年=1，否则 meso_20y/scada_avg")
    private BigDecimal correctRatio;

    @Schema(description = "理论功率累加(kW)")
    private BigDecimal theoryPowerSum;

    @Schema(description = "修正功率累加(kW)")
    private BigDecimal correctedPowerSum;

    @Schema(description = "保证发电量(MWh)")
    private BigDecimal guaranteedGeneration;

    @Schema(description = "折算发电量(MWh)")
    private BigDecimal convertedGeneration;

    @Schema(description = "K(%)=折算/保证*100")
    private BigDecimal kRatio;

    @Schema(description = "功率曲线表格JSON数组")
    private String curveTableJson;

    @Schema(description = "本次计算批次号")
    private String processNo;

    @Schema(description = "整体状态：0未开始 1处理中 2成功 3失败")
    private Integer status;

    @Schema(description = "失败原因")
    private String errorMsg;

    @Schema(description = "计算完成时间")
    private LocalDateTime calcTime;

    @Schema(description = "图一：理论功率曲线图 objectKey")
    private String curveImage1Key;

    @Schema(description = "图二：理论+实测功率对比图 objectKey")
    private String curveImage2Key;

    @Schema(description = "发电量柱状图 objectKey（每台风机一张）")
    private String generationBarImageKey;

    @Schema(description = "功率-推力对比图 objectKey（每台风机一张）")
    private String powerThrustImageKey;

    @Schema(description = "功率-推力图使用的原始数据JSON（机型名称/空气密度/曲线点）")
    private String powerThrustDataJson;

    @Schema(description = "中尺度近20年逐年风速均值JSON（全场统一一份，每台风机行都写同一份）")
    private String mesoAvgWindSpeed20yYearlyJson;
}