package com.green.cloud.ai.enums;

import cn.hutool.json.JSONUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 项目阶段材料枚举
 * 每个材料归属于 ProjectStageEnum 中的某个"大类"（项目阶段）
 */
@Getter
@AllArgsConstructor
public enum ProjectStageFileEnum {

    // ==================== 项目立项 ====================
    PROJECT_INITIATION_MATERIALS("PROJECT_INITIATION_MATERIALS", "立项材料", ProjectStageEnum.PROJECT_INITIATION),
    PROJECT_INITIATION_MEETING_MATERIALS("PROJECT_INITIATION_MEETING_MATERIALS", "立项上会材料", ProjectStageEnum.PROJECT_INITIATION),

    // ==================== 可研审查 ====================
    PROJECT_FEASIBILITY_MATERIALS("PROJECT_FEASIBILITY_MATERIALS", "可研材料", ProjectStageEnum.FEASIBILITY_REVIEW),
    FEASIBILITY_REVIEW_MATERIALS("FEASIBILITY_REVIEW_MATERIALS", "可研审查材料", ProjectStageEnum.FEASIBILITY_REVIEW),

    // ==================== 投资决策 ====================
    INVESTMENT_DECISION_MATERIALS("INVESTMENT_DECISION_MATERIALS", "投决材料", ProjectStageEnum.INVESTMENT_DECISION),
    INVESTMENT_DECISION_MEETING_MATERIALS("INVESTMENT_DECISION_MEETING_MATERIALS", "投决上会材料", ProjectStageEnum.INVESTMENT_DECISION),
    ;

    private final String code;
    private final String desc;
    /** 大类：所属项目阶段 */
    private final ProjectStageEnum stage;

    /** 按"大类"分组的缓存：阶段 -> 该阶段下所有材料（类加载时构建一次） */
    private static final Map<ProjectStageEnum, List<ProjectStageFileEnum>> STAGE_FILE_MAP;

    static {
        STAGE_FILE_MAP = Arrays.stream(values())
                .collect(Collectors.groupingBy(ProjectStageFileEnum::getStage));
    }

    // getByDesc / fromCode / getAllCodes 三个方法保持原样不动 ......

    /**
     * 【大类查询】获取某项目阶段下的所有材料枚举
     * 场景：详情页按"立项 / 可研 / 投决"分组展示附件
     */
    public static List<ProjectStageFileEnum> listByStage(ProjectStageEnum stage) {
        if (stage == null) {
            return Collections.emptyList();
        }
        return STAGE_FILE_MAP.getOrDefault(stage, Collections.emptyList());
    }

    /**
     * 【大类查询】前端只传阶段 code，直接拿该阶段的材料列表
     */
    public static List<ProjectStageFileEnum> listByStageCode(String stageCode) {
        return listByStage(ProjectStageEnum.fromCode(stageCode));
    }

    /**
     * 【大类查询】获取某阶段下所有材料的 code 列表
     * 场景：SQL in 条件 / 按阶段统计附件数量
     */
    public static List<String> listCodesByStage(ProjectStageEnum stage) {
        return listByStage(stage).stream()
                .map(ProjectStageFileEnum::getCode)
                .collect(Collectors.toList());
    }

    /**
     * 【流程校验】项目当前阶段是否已"到达"该材料所属阶段
     * 场景：项目在"可研审查"阶段可传可研材料，不允许传投决材料
     */
    public boolean isStageReached(ProjectStageEnum currentStage) {
        if (currentStage == null || this.stage == null) {
            return false;
        }
        return currentStage.ordinal() >= this.stage.ordinal();
    }

    public static List<Map<String, Object>> buildDictTree() {
        List<Map<String, Object>> tree = new ArrayList<>();
        for (ProjectStageEnum stage : ProjectStageEnum.values()) {
            List<ProjectStageFileEnum> files = listByStage(stage);
            if (files.isEmpty()) {
                continue; // 没有材料的阶段不返回，如"项目施工"
            }
            Map<String, Object> node = new LinkedHashMap<>();
            node.put("stageCode", stage.getCode());
            node.put("stageDesc", stage.getDesc());
            node.put("children", files.stream()
                    .map(f -> Map.of("fileCode", f.getCode(), "fileDesc", f.getDesc()))
                    .collect(Collectors.toList()));
            tree.add(node);
        }
        return tree;
    }

    public static void main(String[] args) {
        System.out.println(JSONUtil.toJsonStr(buildDictTree()));
    }
}
