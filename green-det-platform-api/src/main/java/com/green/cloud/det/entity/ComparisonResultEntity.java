package com.green.cloud.det.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.green.cloud.framework.mybatis.core.dataobject.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 工程量对比结果表 —— 统一存储四个业务域的对比结果
 * <p>
 * 每条记录 = 一次对比中的 一个指标（如道路宽度/纵断高程/土石方量等）。
 * 一次算法回调可写入多条该记录（每个指标一条）。
 * <p>
 * 设计决策：用 taskType 区分域 + taskId 反查调度任务获取 processCode/targetName，
 * 不单独建四张域隔离表，避免后续对比数据字段扩展时维护成本扩散。
 * 冗余设计：待算法明确具体字段后，可拆分为各域专属子表。
 * </p>
 *
 * @author wuxy
 * @date 2026-06-04
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "det_comparison_result", autoResultMap = true)
public class ComparisonResultEntity extends BaseEntity {

    /** 主键 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 项目ID */
    @TableField("project_id")
    private Long projectId;

    /** 调度任务ID（关联 det_xxx_schedule_task） */
    @TableField("task_id")
    private Long taskId;

    /**
     * 任务类型
     * 1 道路
     * 2 风机基础
     * 3 吊装平台
     * 4 升压站
     */
    @TableField("task_type")
    private Integer taskType;

    /** 施工工序代码 */
    @TableField("process_code")
    private Integer processCode;

    /** 施工工序名称 */
    @TableField("process_name")
    private String processName;

    /**
     * 目标名称
     * 道路：路段名（如 X01）；风机：风机编号（如 F01）；
     * 吊装平台：平台名；升压站：建筑物名（如综合楼）
     */
    @TableField("target_name")
    private String targetName;

    /** 对比指标名称（如"宽度""纵断高程""土石方量"等） */
    @TableField("indicator_name")
    private String indicatorName;

    /** 对比指标编码（如 WIDTH/ELEVATION/EARTHWORK 等） */
    @TableField("indicator_code")
    private String indicatorCode;

    /**
     * 设计值（JSON格式，柔性存储）
     * 示例: {"value":4.0,"tolerance":"+0.0","unit":"m"}
     */
    @TableField("design_value_json")
    private String designValueJson;

    /** 单位 */
    private String unit;

    /** 采样总数 */
    @TableField("total_samples")
    private Integer totalSamples;

    /** 合格采样数 */
    @TableField("qualified_samples")
    private Integer qualifiedSamples;

    /** 不合格采样数 */
    @TableField("unqualified_samples")
    private Integer unqualifiedSamples;

    /** 合格率（0-1之间） */
    @TableField("qualification_rate")
    private BigDecimal qualificationRate;

    /** 最小值 */
    @TableField("min_value")
    private BigDecimal minValue;

    /** 最大值 */
    @TableField("max_value")
    private BigDecimal maxValue;

    /** 平均值 */
    @TableField("mean_value")
    private BigDecimal meanValue;

    /**
     * 采样点详情（JSON格式）
     * [{"pointName":"K0+200-1","designValue":4.0,"actualValue":4.05,"qualified":true,"deviation":0.05}]
     */
    @TableField("sample_points_json")
    private String samplePointsJson;

    /** 矢量文件路径（shp/geojson等） */
    @TableField("vector_file_path")
    private String vectorFilePath;

    /** 调度任务的回调时间（冗余，方便查询不用JOIN） */
    @TableField("callback_time")
    private LocalDateTime callbackTime;
}
