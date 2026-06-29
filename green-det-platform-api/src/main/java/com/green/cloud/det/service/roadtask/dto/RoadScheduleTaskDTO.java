package com.green.cloud.det.service.roadtask.dto;

import lombok.Data;

import java.util.List;

/**
 * 道路施工调度任务DTO
 *
 * @author wuxy
 * @date 2026-03-18
 */
@Data
public class RoadScheduleTaskDTO {

    /**
     * 任务ID
     */
    private Long taskId;

    /**
     * 文件处理 ID
     */
    private Long fileProcessId;


    /**
     * 任务类型
     */
    private String taskType;

    /**
     * 路段名称
     */
    private String roadName;

    /**
     * 起始桩号
     */
    private String startPile;

    /**
     * 结束桩号
     */
    private String endPile;

    /**
     * 施工工序代码
     */
    private Integer processCode;

    /**
     * 施工工序名称
     */
    private String processName;

    /**
     * 任务状态
     * PENDING - 待处理
     * PROCESSING - 处理中
     * COMPLETED - 已完成
     * FAILED - 失败
     */
    private String status;

    /**
     * 开始日期（第一个文件的日期）
     */
    private String startDate;

    /**
     * 结束日期（最后一个文件的日期）
     */
    private String endDate;

    /**
     * 包含的点云文件列表
     */
    private List<RoadPointCloudFileDTO> fileList;

    /**
     * 任务描述
     */
    private String description;

    /**
     * 远程基础路径
     */
    private String remoteBasePath;

    /**
     * 本地保存路径
     */
    private String localPath;

    /**
     * 完工状态
     * 0 未完工
     * 1 完工
     * 2 废弃
     */
    private Integer processStatus;


    /**
     * 是否特殊工序 任务  该任务不用差值  只需要生成 对应的 tif 文件
     */
    private Boolean specialProcess = false;

    private  Long projectId;

}
