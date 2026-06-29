package com.green.cloud.det.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.green.cloud.framework.mybatis.core.dataobject.BaseEntity;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 道路施工调度任务表
 *
 * @author wuxy
 * @date 2026-03-18
 */
@Data
@TableName(value = "det_road_schedule_task", autoResultMap = true)
public class DetRoadScheduleTaskPO extends BaseEntity {

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 任务编号（路段_桩号_工序）
     */
    private String taskNo;


    @TableField("project_id")
    private Long projectId;
    /**
     * 文件处理 ID  HuadianNewFileProcessPO
     */
    private Long fileProcessId;
    /**
     * 路段名称（X01/G01）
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
     * 00 原始地貌
     * 01 土石方
     * 02 垫层
     * 03 基层
     * 04 面层
     * 05 换填
     * 06 挡墙
     * 07 边沟
     */
    private Integer processCode;

    /**
     * 施工工序名称
     */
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
    private String startDate;

    /**
     * 结束日期（最后一个文件的日期）
     */
    private String endDate;

    /**
     * 文件数量
     */
    private Integer fileCount;

    /**
     * 包含的文件列表（JSON格式）
     */
    private String fileListJson;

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
     * 开始处理时间
     */
    private LocalDateTime startTime;

    /**
     * 完成时间
     */
    private LocalDateTime finishTime;

    /**
     * 失败原因
     */
    private String failReason;

    /**
     * 三方接口URL
     */
    private String thirdPartyUrl;

    /**
     * 发送请求参数（JSON格式）
     */
    private String requestParamsJson;

    /**
     * 三方回调数据（JSON格式）
     */
    private String callbackDataJson;

    /**
     * 回调时间
     */
    private LocalDateTime callbackTime;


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
    private Integer specialProcess;
}
