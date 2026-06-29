package com.green.cloud.ai.service.roadtask.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 道路第三方回调DTO
 */
@Data
public class RoadThirdCallBackDTO {

    /** 任务ID */
    private Long taskId;

    /** 项目ID */
    private Long projectId;

    /** 文件数量 */
    private Integer fileCount;

    /** 是否成功 */
    private Boolean success;

    /** 消息 */
    private String message;

    /** 输出文件列表 */
    private List<String> outputFiles;

    /** 体积计算结果 */
    private VolumeJson volumeJson;

    /**
     * 体积计算结果
     */
    @Data
    public static class VolumeJson {

        /** 输入LAS文件A路径 */
        private String inputLasA;

        /** 输入LAS文件B路径 */
        private String inputLasB;

        /** 边界shp文件路径 */
        private String boundaryShp;

        /** 输出diff tif文件路径 */
        private String outputDiffTif;

        /** sigma dz输入值 */
        private BigDecimal sigmaDzInput;

        /** 原始格子大小A */
        private BigDecimal rawCellSizeA;

        /** 原始格子大小B */
        private BigDecimal rawCellSizeB;

        /** 原始共享格子大小 */
        private BigDecimal rawSharedCellSize;

        /** 标准化共享格子大小 */
        private BigDecimal normalizedSharedCellSize;

        /** 舍入比例 */
        private String roundingScale;

        /** 总格子数 */
        private Long cellsTotal;

        /** 使用的格子数 */
        private Long cellsUsed;

        /** 像素宽度 */
        private BigDecimal pixelWidth;

        /** 像素高度 */
        private BigDecimal pixelHeight;

        /** 格子面积 */
        private BigDecimal cellArea;

        /** 有效面积 */
        private BigDecimal validArea;

        /** 挖方体积 */
        private BigDecimal cutVolume;

        /** 填方体积 */
        private BigDecimal fillVolume;

        /** 净体积 */
        private BigDecimal netVolume;

        /** 最小差异值 */
        private BigDecimal minDiff;

        /** 最大差异值 */
        private BigDecimal maxDiff;

        /** 平均差异值 */
        private BigDecimal meanDiff;
    }
}
