package com.green.cloud.det.api.dto.req;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 工程量对比回调DTO（算法 → 后端）
 * <p>
 * 每次对比是当前点云数据与上一次点云数据的差异化对比，
 * 由算法完成计算后通过此回调推送给后端存储。
 * </p>
 *
 * @author wuxy
 * @date 2026-06-04
 */
@Data
public class ComparisonCallbackDTO {

    @ApiModelProperty("调度任务ID")
    private Long taskId;

    @ApiModelProperty("项目ID")
    private Long projectId;

    @ApiModelProperty("任务类型 1:道路 2:风机基础 3:吊装平台 4:升压站")
    private Integer taskType;

    @ApiModelProperty("是否成功")
    private Boolean success;

    @ApiModelProperty("消息")
    private String message;

    @ApiModelProperty("输出的文件列表")
    private List<String> outputFiles;

    /**
     * 对比指标列表
     * <p>
     * 每个对比指标为一项，如道路宽度/纵断高程/厚度等。
     * 算法的回调数据按指标粒度组织，一组对比回调可包含多个对比指标。
     * </p>
     */
    @ApiModelProperty("对比指标列表")
    private List<ComparisonIndicatorDTO> indicators;

    // ==================== 指标条目 ====================

    /**
     * 单个对比指标
     */
    @Data
    public static class ComparisonIndicatorDTO {

        /** 指标名称（如"宽度""纵断高程""厚度""土石方量"等） */
        @ApiModelProperty("指标名称")
        private String indicatorName;

        /** 指标编码（如 WIDTH/ELEVATION/THICKNESS/EARTHWORK 等） */
        @ApiModelProperty("指标编码")
        private String indicatorCode;

        /** 设计值（JSON字符串，灵活存储） */
        @ApiModelProperty("设计值JSON")
        private String designValueJson;

        /** 单位 */
        @ApiModelProperty("单位")
        private String unit;

        /** 采样总数 */
        @ApiModelProperty("采样总数")
        private Integer totalSamples;

        /** 合格采样数 */
        @ApiModelProperty("合格采样数")
        private Integer qualifiedSamples;

        /** 不合格采样数 */
        @ApiModelProperty("不合格采样数")
        private Integer unqualifiedSamples;

        /** 合格率（0-1之间） */
        @ApiModelProperty("合格率")
        private BigDecimal qualificationRate;

        /** 最小值 */
        @ApiModelProperty("最小值")
        private BigDecimal minValue;

        /** 最大值 */
        @ApiModelProperty("最大值")
        private BigDecimal maxValue;

        /** 平均值 */
        @ApiModelProperty("平均值")
        private BigDecimal meanValue;

        /**
         * 采样点详情（JSON格式）
         * <p>
         * 格式: [{"pointName":"K0+200-1","designValue":4.0,"actualValue":4.05,"qualified":true,"deviation":0.05}]
         * </p>
         */
        @ApiModelProperty("采样点详情JSON")
        private String samplePointsJson;

        /** 矢量文件路径（shp/geojson等） */
        @ApiModelProperty("矢量文件路径")
        @JsonProperty("vector_file_path")
        private String vectorFilePath;
    }
}
