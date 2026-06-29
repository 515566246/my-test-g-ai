package com.green.cloud.det.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.green.cloud.framework.mybatis.core.dataobject.BaseEntity;
import lombok.Data;

/**
 * 升压站施工调度任务表
 *
 * @author wuxy
 * @date 2026-04-24
 */
@Data
@TableName(value = "det_substation_schedule_task", autoResultMap = true)
public class DetSubstationScheduleTaskPO extends BaseEntity {

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 任务编号（建筑物编号_工序_日期）
     */
    private String taskNo;

    /**
     * 项目ID
     */
    @TableField("project_id")
    private Long projectId;

    /**
     * 文件处理ID
     */
    @TableField("file_process_id")
    private Long fileProcessId;

    /**
     * 建筑物编号（如S01）
     */
    @TableField("building_code")
    private String buildingCode;

    /**
     * 建筑物名称
     */
    @TableField("building_name")
    private String buildingName;

    /**
     * 施工工序代码
     * 00 原始地貌
     * 01 场地平整
     * 02 基坑开挖
     * 03 垫层
     * 04 底板钢筋
     * 05 底板浇筑
     * 06 基础钢筋绑扎
     * 07 基础浇筑
     * 08 框架钢筋绑扎（墙+顶板）
     * 09 框架浇筑
     * 10 升压站总平
     * 11 设备安装
     */
    @TableField("process_code")
    private Integer processCode;

    /**
     * 施工工序名称
     */
    @TableField("process_name")
    private String processName;

    /**
     * 任务状态
     * PENDING - 待处理
     * DISPATCHED - 已分发
     * PROCESSING - 处理中
     * EXCHANGE - 转换中
     * COMPLETED - 已完成
     * FAILED - 失败
     */
    private String status;

    /**
     * 开始日期（第一个文件的日期）
     */
    @TableField("start_date")
    private String startDate;

    /**
     * 结束日期（最后一个文件的日期）
     */
    @TableField("end_date")
    private String endDate;

    /**
     * 文件数量
     */
    @TableField("file_count")
    private Integer fileCount;

    /**
     * 包含的文件列表（JSON格式）
     */
    @TableField("file_list_json")
    private String fileListJson;

    /**
     * 远程基础路径
     */
    @TableField("remote_base_path")
    private String remoteBasePath;

    /**
     * 本地保存路径
     */
    @TableField("local_path")
    private String localPath;

    /**
     * 任务描述
     */
    private String description;

    /**
     * 开始处理时间
     */
    @TableField("start_time")
    private java.time.LocalDateTime startTime;

    /**
     * 完成时间
     */
    @TableField("finish_time")
    private java.time.LocalDateTime finishTime;

    /**
     * 失败原因
     */
    @TableField("fail_reason")
    private String failReason;

    /**
     * 三方接口URL
     */
    @TableField("third_party_url")
    private String thirdPartyUrl;

    /**
     * 发送请求参数（JSON格式）
     */
    @TableField("request_params_json")
    private String requestParamsJson;

    /**
     * 三方任务ID
     */
    @TableField("third_party_task_id")
    private String thirdPartyTaskId;

    /**
     * 三方回调数据（JSON格式）
     */
    @TableField("callback_data_json")
    private String callbackDataJson;

    /**
     * 回调时间
     */
    @TableField("callback_time")
    private java.time.LocalDateTime callbackTime;

    /**
     * 完工状态
     * 0 未完工
     * 1 完工
     * 2 废弃
     */
    @TableField("process_status")
    private Integer processStatus;

    /**
     * 是否特殊工序 任务  该任务不用差值  只需要生成 对应的 tif 文件
     */
    private Integer specialProcess;
}
