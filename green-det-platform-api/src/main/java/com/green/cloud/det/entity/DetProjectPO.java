package com.green.cloud.det.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.green.cloud.framework.mybatis.core.dataobject.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 项目表
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "det_project", autoResultMap = true)
public class DetProjectPO extends BaseEntity {

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 项目对应服务器的文件夹地址
     */
    private String projectLocalPath;

    /**
     * 项目编号（系统生成）
     */
    private String projectCode;

    /**
     * 项目名称
     */
    private String projectName;

    /**
     * 省份
     */
    private String province;

    /**
     * 城市
     */
    private String city;

    /**
     * 区县
     */
    private String district;

    /**
     * 详细地址
     */
    private String address;

    /**
     * 项目中心点经度
     */
    private BigDecimal longitude;

    /**
     * 项目中心点纬度
     */
    private BigDecimal latitude;

    /**
     * 施工开始日期
     */
    private LocalDate startDate;

    /**
     * 施工截止日期
     */
    private LocalDate endDate;

    /**
     * 项目负责人用户ID
     */
    private Long managerId;

    /**
     * 项目负责人姓名（冗余）
     */
    private String managerName;

    /**
     * 项目负责人手机号（冗余）
     */
    private String managerPhone;

    /**
     * 项目状态：PENDING-待启动 IN_PROGRESS-施工中 SUSPENDED-暂停中 COMPLETED-已完工
     */
    private String status;

    /**
     * 当前状态开始日期
     */
    private LocalDate statusStartDate;

    /**
     * 施工进度百分比（0-100）
     */
    private BigDecimal progress;

    /**
     * 项目简介
     */
    private String description;

    /**
     * 场区内容 内容
     */
    private String areaContent;
    /**
     * 风机点位 内容
     */
    private String fjContent;

}
