package com.green.cloud.det.service.roadtask.dto;

import lombok.Data;

import java.util.List;

/**
 * 任务回调结果DTO
 */
@Data
public class TaskCallbackResultDTO {

    /**
     * 任务ID
     */
    private Long taskId;

    /**
     * 项目ID
     */
    private Long projectId;

    /**
     * 文件数量
     */
    private Integer fileCount;

    /**
     * 是否成功
     */
    private Boolean success;

    /**
     * 消息
     */
    private String message;

    /**
     * 输出文件路径列表
     */
    private List<String> outputFiles;

    /**
     * 体积计算相关JSON数据
     */
    private VolumeParamDTO volumeJson;


    @Data
    public static class VolumeParamDTO {
        private String input_las_a;
        private String input_las_b;
        private String boundary_shp;
        private String output_diff_tif;
        private String sigma_dz_input;
        private Double raw_cell_size_a;
        private Double raw_cell_size_b;
        private Double raw_shared_cell_size;
        private Double normalized_shared_cell_size;
        private String rounding_scale;
        private Long cells_total;
        private Long cells_used;
        private String pixel_width;
        private String pixel_height;
        private String cell_area;
        private String valid_area;
        private String cut_volume;
        private String fill_volume;
        private String net_volume;
        private String min_diff;
        private String max_diff;
        private String mean_diff;
    }
}