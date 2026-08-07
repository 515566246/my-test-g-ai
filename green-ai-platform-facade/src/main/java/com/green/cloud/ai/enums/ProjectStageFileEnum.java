package com.green.cloud.ai.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 项目阶段
 */
@Getter
@AllArgsConstructor
public enum ProjectStageFileEnum {

    PRELIMINARY_SELECTION("PRELIMINARY_SELECTION", "初步遴选"),
    PROJECT_RESERVE("PROJECT_RESERVE", "项目储备"),
    PROJECT_INITIATION("PROJECT_INITIATION", "项目立项"),
    FEASIBILITY_REVIEW("FEASIBILITY_REVIEW", "可研审查"),
    INVESTMENT_DECISION("INVESTMENT_DECISION", "投资决策"),
    PROJECT_CONSTRUCTION("PROJECT_CONSTRUCTION", "项目施工"),
    PROJECT_OPERATION("PROJECT_OPERATION", "项目运营");

    private final String code;
    private final String desc;

    /**
     * 1. 【基础完善】根据描述获取枚举
     * 场景：前端传来中文描述“项目立项”，需要转成枚举存入数据库
     */
    public static ProjectStageFileEnum getByDesc(String desc) {
        if (desc == null) {
            return null;
        }
        for (ProjectStageFileEnum value : values()) {
            if (value.getDesc().equals(desc)) {
                return value;
            }
        }
        return null;
    }

    /**
     * 2. 【基础完善】根据 Code 获取枚举（优化版，使用 Java 8 Stream）
     */
    public static ProjectStageFileEnum fromCode(String code) {
        if (code == null) {
            return null;
        }
        return Arrays.stream(values())
                .filter(e -> e.getCode().equals(code))
                .findFirst()
                .orElse(null);
    }

    /**
     * 3. 【流程控制】获取所有阶段的 Code 列表
     * 场景：后端校验前端传来的 status 是否合法（if (!list.contains(input)) error）
     */
    public static List<String> getAllCodes() {
        return Arrays.stream(values())
                .map(ProjectStageFileEnum::getCode)
                .collect(Collectors.toList());
    }

    /**
     * 4. 【流程控制】判断当前阶段是否在指定阶段之后
     * 场景：判断项目是否已经通过了某个节点（例如：只有“投资决策”之后的阶段才能允许“合同签署”）
     * 注意：依赖 ordinal() 顺序，请勿随意调整枚举定义顺序
     */
    public boolean isAfter(ProjectStageFileEnum targetStage) {
        return this.ordinal() > targetStage.ordinal();
    }

    /**
     * 5. 【业务逻辑】判断项目是否已开始执行
     * 场景：统计有多少项目已经落地开工了（投资决策及以后算落地）
     */
    public boolean isStarted() {
        // 假设从“投资决策”开始算正式开始
        return this.ordinal() >= INVESTMENT_DECISION.ordinal();
    }

    /**
     * 6. 【前端展示】获取下一个阶段
     * 场景：项目详情页显示“下一步：投资决策”
     */
    public ProjectStageFileEnum getNextStage() {
        ProjectStageFileEnum[] values = values();
        // 如果是最后一个阶段，则没有下一步
        if (this.ordinal() == values.length - 1) {
            return null;
        }
        return values[this.ordinal() + 1];
    }
}
