package com.green.cloud.det.service.hoistplatform.dto;

import lombok.Data;

import java.util.List;

/**
 * 吊装平台调度任务DTO
 *
 * @author wuxy
 * @date 2026-04-24
 */
@Data
public class HoistPlatformScheduleTaskDTO {

    /**
     * 任务编号（风机编号_工序_日期）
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
     * 吊装平台编号（如P01）
     */
    private String platformCode;

    /**
     * 风机编号
     */
    private String turbineNo;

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
    private List<HoistPlatformPointCloudFileDTO> fileList;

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
