package com.green.cloud.ai.enums;


import cn.hutool.json.JSONUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 项目阶段材料 - 子材料枚举（二级字典）
 * 挂载在 ProjectStageFileEnum（材料大类）之下
 */
@Getter
@AllArgsConstructor
public enum ProjectStageFileSubEnum {

    // ==================== 立项上会材料 下 ====================
    PIM_TO_NEW_ENERGY_COMPANY("PIM_TO_NEW_ENERGY_COMPANY", "to新能源公司", -1L,
            ProjectStageFileEnum.PROJECT_INITIATION_MEETING_MATERIALS),
    PIM_TO_SHAANXI_COMPANY("PIM_TO_SHAANXI_COMPANY", "to陕西公司", -1L,
            ProjectStageFileEnum.PROJECT_INITIATION_MEETING_MATERIALS),
    PIM_SHAANXI_COMPANY("PIM_SHAANXI_COMPANY", "陕西公司", -1L,
            ProjectStageFileEnum.PROJECT_INITIATION_MEETING_MATERIALS),

    // ==================== 可研审查材料 下 ====================
    FER_TO_NEW_ENERGY_COMPANY("FER_TO_NEW_ENERGY_COMPANY", "to新能源公司", -1L,
            ProjectStageFileEnum.FEASIBILITY_REVIEW_MATERIALS),

    // ==================== 投决上会材料 下 ====================
    IDM_TO_NEW_ENERGY_COMPANY("IDM_TO_NEW_ENERGY_COMPANY", "to新能源公司", -1L,
            ProjectStageFileEnum.INVESTMENT_DECISION_MEETING_MATERIALS),
    IDM_TO_SHAANXI_COMPANY("IDM_TO_SHAANXI_COMPANY", "to陕西公司", -1L,
            ProjectStageFileEnum.INVESTMENT_DECISION_MEETING_MATERIALS),
    IDM_SHAANXI_COMPANY("IDM_SHAANXI_COMPANY", "陕西公司", -1L,
            ProjectStageFileEnum.INVESTMENT_DECISION_MEETING_MATERIALS),
    IDM_TO_GROUP("IDM_TO_GROUP", "to集团", -1L,
            ProjectStageFileEnum.INVESTMENT_DECISION_MEETING_MATERIALS),
    IDM_APPROVAL_TO_NEW_ENERGY_COMPANY("IDM_APPROVAL_TO_NEW_ENERGY_COMPANY", "投资决策批复(to新能源公司)", -1L,
            ProjectStageFileEnum.INVESTMENT_DECISION_MEETING_MATERIALS),
    ;

    private final String code;
    private final String desc;
    /** 字典id，待字典系统分配后替换（-1 = 未配置） */
    private final Long configDataId;
    /** 父级材料大类 */
    private final ProjectStageFileEnum parent;

    /** 按"父级材料"分组的缓存：类加载时构建一次 */
    private static final Map<ProjectStageFileEnum, List<ProjectStageFileSubEnum>> PARENT_CHILDREN_MAP;

    static {
        PARENT_CHILDREN_MAP = Arrays.stream(values())
                .collect(Collectors.groupingBy(ProjectStageFileSubEnum::getParent));
    }

    /**
     * 根据 code 或 desc 查找（无父级限定）
     * 注意：desc 如 "to新能源公司" 在多个父级下重复，此方法只返回第一个命中
     */
    public static ProjectStageFileSubEnum fromCodeOrDesc(String str) {
        if (str == null || str.isEmpty()) {
            return null;
        }
        return Arrays.stream(values())
                .filter(e -> e.getCode().equals(str) || e.getDesc().equals(str))
                .findFirst()
                .orElse(null);
    }

    /**
     * 【推荐】在指定父级范围内查找，避免同名子项跨父级歧义
     */
    public static ProjectStageFileSubEnum fromCodeOrDesc(ProjectStageFileEnum parent, String str) {
        if (str == null || str.isEmpty()) {
            return null;
        }
        return listByParent(parent).stream()
                .filter(e -> e.getCode().equals(str) || e.getDesc().equals(str))
                .findFirst()
                .orElse(null);
    }

    /** 【子项查询】获取某材料大类下的所有子材料 */
    public static List<ProjectStageFileSubEnum> listByParent(ProjectStageFileEnum parent) {
        if (parent == null) {
            return Collections.emptyList();
        }
        return PARENT_CHILDREN_MAP.getOrDefault(parent, Collections.emptyList());
    }

    /** 【子项查询】前端只传材料大类 code，直接拿子材料列表 */
    public static List<ProjectStageFileSubEnum> listByParentCode(String parentCode) {
        return listByParent(ProjectStageFileEnum.fromCodeOrDesc(parentCode));
    }

    /** 【子项查询】某大类下所有子材料 code 列表，场景：SQL in 条件 / 按大类统计 */
    public static List<String> listCodesByParent(ProjectStageFileEnum parent) {
        return listByParent(parent).stream()
                .map(ProjectStageFileSubEnum::getCode)
                .collect(Collectors.toList());
    }

    /**
     * 【增强版三级字典树】阶段 -> 材料大类 -> 子材料
     * 没有子项的大类输出空 children，保持前端三级结构一致
     */
    public static List<Map<String, Object>> buildDictTree() {
        List<Map<String, Object>> tree = new ArrayList<>();
        for (ProjectStageEnum stage : ProjectStageEnum.values()) {
            List<ProjectStageFileEnum> files = ProjectStageFileEnum.listByStage(stage);
            if (files.isEmpty()) {
                continue;
            }
            Map<String, Object> stageNode = new LinkedHashMap<>();
            stageNode.put("stageCode", stage.getCode());
            stageNode.put("stageDesc", stage.getDesc());

            List<Map<String, Object>> fileNodes = new ArrayList<>();
            for (ProjectStageFileEnum f : files) {
                Map<String, Object> fileNode = new LinkedHashMap<>();
                fileNode.put("fileCode", f.getCode());
                fileNode.put("fileDesc", f.getDesc());

                List<Map<String, Object>> children = listByParent(f).stream()
                        .map(s -> {
                            Map<String, Object> c = new LinkedHashMap<>();
                            c.put("subCode", s.getCode());
                            c.put("subDesc", s.getDesc());
                            return c;
                        })
                        .collect(Collectors.toList());
                // 如果业务要求"无子项就不输出 children"，改为：if (!children.isEmpty()) fileNode.put(...)
                fileNode.put("secondary_business_title", children);
                fileNodes.add(fileNode);
            }
            stageNode.put("secondary_business_title", fileNodes);
            tree.add(stageNode);
        }
        return tree;
    }

    public static void main(String[] args) {
        System.out.println(JSONUtil.toJsonStr(buildDictTree()));
    }
}
