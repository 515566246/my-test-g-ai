package com.green.cloud.ai.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.green.cloud.ai.api.dto.resp.ReportParamResultDTO;
import com.green.cloud.framework.mybatis.core.dataobject.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.math.BigDecimal;
import java.util.List;

/**
 * <p>
 * 项目关联关系表：用于AI项目与外部可研项目的关联绑定
 * </p>
 *
 * @author xq
 * @since 2026-07-14
 */
@Getter
@Setter
@Accessors(chain = true)
@TableName(value = "project_relation",autoResultMap = true)
public class ProjectRelation extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * AI项目主键ID
     */
    private Long aiProjectId;

    /**
     * 可研项目在原系统中的ID
     */
    private Long reportProjectId;

    /**
     * 可研项目项目编号
     */
    private String reportProjectCode;

    /**
     * 可研项目项目名称（冗余存储）
     */
    private String reportProjectName;

    /**
     * 创建的项目类型对应reporti.item_type 对应  com.green.cloud.product.wind.enums.project.ProjectTypeEnum 枚举
     *     WIND_POWER_PROJECT(1, "一键风电可研（集中式）"),
     *     AUTO_DEVICE_POINT_PROJECT(2, "AI找风资源"),
     *     PROPOSAL_PROJECT(3, "项目建议书"),
     *     WIND_POWER_PROJECT_2(4, "一键风电可研（分散式）"),
     *     WIND_POWER_PROJECT_5(5, "一键风电可研（基地项目）"),
     */
    @Schema(description = "创建的项目类型对应reporti.item_type 对应  com.green.cloud.product.wind.enums.project.ProjectTypeEnum 枚举" +
            " WIND_POWER_PROJECT(1, \"一键风电可研（集中式）\"), AUTO_DEVICE_POINT_PROJECT(2, \"AI找风资源\"), PROPOSAL_PROJECT(3, \"项目建议书\" ) , WIND_POWER_PROJECT_2(4, \"一键风电可研（分散式）\"), WIND_POWER_PROJECT_5(5, \"一键风电可研（基地项目）\")")
    private Integer reportItemType;

    /*public enum ProjectStatusEnum {
        DRAFT(1, "草稿"),
        CALCULATING(2, "初始化"),
        QUEUED(3, "排队中"),
        CALCULATION_IN_PROGRESS(4, "计算中"),
        PAUSED(5, "异常暂停"),
        CALCULATION_TERMINATED(6, "计算终止"),
        CALCULATION_COMPLETED(7, "计算完成"),
        FILE_PARSED(8, "文件待解析"),
        COMPLETED(9, "审核完成");*/
    @Schema(description = "可研项目状态快照(来自report_project.project_status);9=计算完成终态")
    private Integer reportProjectStatus;

    @Schema(description = "参数同步标记:0-未同步 1-已同步")
    private Integer isSynCompleted;

    @Schema(description = "可研计算结果完整参数JSON(ReportParamResultDTO)")
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<ReportParamResultDTO> reportParamResult;

    /**
     * 创建源
     * ProjectRelationCreateTypeEnum 枚举
 *     USER_UPLOAD( 2, "手动上传关联"),
 *     USER( 1, "用户创建"),
 *     AI_CALCULATION( 0, "智能选址"); // 对应回调创建
     */
    private Integer createType;
    /**
     *  是否定稿  0 - 未定稿 1 - 已定稿
     */
    private Integer isSelected;

    private BigDecimal currentProjectCapacity;

    /**
     * 项目总规划装机容量
     */
    private BigDecimal totalProjectCapacity;

    /**
     * 资本金财务内部收益率%
     */
    private BigDecimal capitalFinancialRate;

    private String reportUrl;
}
