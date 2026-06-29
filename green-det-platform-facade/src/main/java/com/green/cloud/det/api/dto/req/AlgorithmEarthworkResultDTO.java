package com.green.cloud.det.api.dto.req;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 土石方算法回调结果DTO
 */
@Data
public class AlgorithmEarthworkResultDTO {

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
