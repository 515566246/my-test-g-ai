package com.green.cloud.det.api.dto.req;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

// 引入对比指标 DTO（内嵌在 earthwork 回调中，不独立回调）

@Data
public class AlgorithmEarthworkDTO {

    @ApiModelProperty("任务 id")
    private Long taskId;
    @ApiModelProperty("项目 id")
    private Long projectId;
    @ApiModelProperty("ProjectProcessTypeEnum  1:道路 2:风机基础 3:升压站 4:吊装平台 ")
    private Integer taskType;
    @ApiModelProperty("是否成功")
    private Boolean success;
    @ApiModelProperty("算法参数 -前端使用")
    private String fd_param;
    @ApiModelProperty("输出的文件")
    private List<String> outputFiles;
    @ApiModelProperty("文件数量  ")
    private Integer fileCount;
//    @ApiModelProperty("土石方返回的量 ")
//    private EarthworkVolumeDTO earthworkVVolume;
//    @ApiModelProperty("风机基础钢筋捆绑的量")
//    private DeviceSteelVolume deviceSteelVolume;

    /**
     * 工程量对比指标列表（与土石方数据同一次回调推送，不独立回调）
     * <p>
     * 每个对比指标为一项（如道路宽度/纵断高程/土石方量等），
     * 算法完成差异化计算后嵌入 earthwork 回调整体推送。
     * 为空时不触发对比数据处理。
     * </p>
     */
//    @ApiModelProperty("工程量对比指标列表")
//    private List<ComparisonCallbackDTO.ComparisonIndicatorDTO> comparisonIndicators;

    @Data
    public static class EarthworkVolumeDTO {

        /**
         * 输入LAS文件A路径
         */
        @JsonProperty("input_las_a")
        private String inputLasA;

        /**
         * 输入LAS文件B路径
         */
        @JsonProperty("input_las_b")
        private String inputLasB;

        /**
         * 边界shp文件路径
         */
        @JsonProperty("boundary_shp")
        private String boundaryShp;

        /**
         * 输出差异tif文件路径
         */
        @JsonProperty("output_diff_tif")
        private String outputDiffTif;

        /**
         * sigma_dz输入值
         */
        @JsonProperty("sigma_dz_input")
        private BigDecimal sigmaDzInput;

        /**
         * 原始像元大小A
         */
        @JsonProperty("raw_cell_size_a")
        private BigDecimal rawCellSizeA;

        /**
         * 原始像元大小B
         */
        @JsonProperty("raw_cell_size_b")
        private BigDecimal rawCellSizeB;

        /**
         * 原始共享像元大小
         */
        @JsonProperty("raw_shared_cell_size")
        private BigDecimal rawSharedCellSize;

        /**
         * 归一化共享像元大小
         */
        @JsonProperty("normalized_shared_cell_size")
        private BigDecimal normalizedSharedCellSize;

        /**
         * 舍入比例
         */
        @JsonProperty("rounding_scale")
        private String roundingScale;

        /**
         * 总像元数
         */
        @JsonProperty("cells_total")
        private Integer cellsTotal;

        /**
         * 使用的像元数
         */
        @JsonProperty("cells_used")
        private Integer cellsUsed;

        /**
         * 像素宽度
         */
        @JsonProperty("pixel_width")
        private BigDecimal pixelWidth;

        /**
         * 像素高度
         */
        @JsonProperty("pixel_height")
        private BigDecimal pixelHeight;

        /**
         * 像元面积
         */
        @JsonProperty("cell_area")
        private BigDecimal cellArea;

        /**
         * 有效面积
         */
        @JsonProperty("valid_area")
        private BigDecimal validArea;

        /**
         * 挖方体积
         */
        @JsonProperty("cut_volume")
        private BigDecimal cutVolume;

        /**
         * 填方体积
         */
        @JsonProperty("fill_volume")
        private BigDecimal fillVolume;

        /**
         * 净体积
         */
        @JsonProperty("net_volume")
        private BigDecimal netVolume;

        /**
         * 最小差异值
         */
        @JsonProperty("min_diff")
        private BigDecimal minDiff;

        /**
         * 最大差异值
         */
        @JsonProperty("max_diff")
        private BigDecimal maxDiff;

        /**
         * 平均差异值
         */
        @JsonProperty("mean_diff")
        private BigDecimal meanDiff;
    }

    @Data
    public static class DeviceSteelVolume {

    }

}
