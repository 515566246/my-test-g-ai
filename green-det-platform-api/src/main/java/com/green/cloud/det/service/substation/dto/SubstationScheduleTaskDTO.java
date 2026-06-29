package com.green.cloud.det.service.substation.dto;

import lombok.Data;

import java.util.List;

/**
 * 升压站调度任务DTO
 *
 * @author wuxy
 * @date 2026-04-24
 */
@Data
public class SubstationScheduleTaskDTO {

    /**
     * 任务编号（建筑物编号_工序_日期）
     */
    private String taskNo;

    /**
     * 项目ID
     */
    private Long projectId;

    /**
     * 文件处理ID
     */
    private Long fileProcessId;

    /**
     * 建筑物编号（如S01）
     */
    private String buildingCode;

    /**
     * 建筑物名称
     */
    private String buildingName;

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
     */
    private String status;

    /**
     * 开始日期
     */
    private String startDate;

    /**
     * 结束日期
     */
    private String endDate;

    /**
     * 文件数量
     */
    private Integer fileCount;

    /**
     * 参与任务的文件列表
     */
    private List<SubstationPointCloudFileDTO> fileList;

    /**
     * 远程基础路径
     */
    private String remoteBasePath;

    /**
     * 本地保存路径
     */
    private String localPath;

    /**
     * 任务描述
     */
    private String description;

    /**
     * 完工状态
     */
    private Integer processStatus;

    /**
     * 远程文件路径（单个文件时使用）
     */
    private String remoteFilePath;

    private Integer specialProcess;
}
