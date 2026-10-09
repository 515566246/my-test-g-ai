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
    PROJECT_INITIATION_MATERIALS("PROJECT_INITIATION_MATERIALS", "立项材料",103L, ProjectStageEnum.PROJECT_INITIATION),//字典已给
    PROJECT_INITIATION_MEETING_MATERIALS("PROJECT_INITIATION_MEETING_MATERIALS", "立项上会材料", -1L,ProjectStageEnum.PROJECT_INITIATION),

    // ==================== 可研审查 ====================
    PROJECT_FEASIBILITY_MATERIALS("PROJECT_FEASIBILITY_MATERIALS", "可研材料",-1L, ProjectStageEnum.FEASIBILITY_REVIEW),
    FEASIBILITY_REVIEW_MATERIALS("FEASIBILITY_REVIEW_MATERIALS", "可研审查上会材料", -1L,ProjectStageEnum.FEASIBILITY_REVIEW),

    // ==================== 投资决策 ====================
    INVESTMENT_DECISION_MATERIALS("INVESTMENT_DECISION_MATERIALS", "投决材料", 105L, ProjectStageEnum.INVESTMENT_DECISION), //字典已给
    INVESTMENT_DECISION_MEETING_MATERIALS("INVESTMENT_DECISION_MEETING_MATERIALS", "投决上会材料",-1L, ProjectStageEnum.INVESTMENT_DECISION),
    ;

    private final String code;
    private final String desc;
    /** 大类：初始化配置的字典id */
    private final Long configDataId;
    /** 大类：所属项目阶段 */
    private final ProjectStageEnum stage;


    /** 按"大类"分组的缓存：阶段 -> 该阶段下所有材料（类加载时构建一次） */
    private static final Map<ProjectStageEnum, List<ProjectStageFileEnum>> STAGE_FILE_MAP;

    static {
        STAGE_FILE_MAP = Arrays.stream(values())
                .collect(Collectors.groupingBy(ProjectStageFileEnum::getStage));
    }


    /**
     * 根据 code 或 desc 查找枚举（支持传英文 code 或中文描述）
     * 场景：前端可能传 "PROJECT_INITIATION_MATERIALS"，也可能传 "立项材料"
     */
    public static ProjectStageFileEnum fromCodeOrDesc(String str) {
        if (str == null || str.isEmpty()) {
            return null;
        }
        return Arrays.stream(values())
                .filter(e -> e.getCode().equals(str) || e.getDesc().equals(str))
                .findFirst()
                .orElse(null);
    }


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
