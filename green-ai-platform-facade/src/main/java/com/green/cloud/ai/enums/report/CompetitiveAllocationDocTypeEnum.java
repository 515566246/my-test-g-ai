package com.green.cloud.ai.enums.report;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 竞配申请文件子类型枚举
 * 仅用于前端下拉展示，不落库
 */
@Getter
@AllArgsConstructor
public enum CompetitiveAllocationDocTypeEnum {

    /** 压覆矿审查请示 */
    OVERBURDEN_MINERAL("OVERBURDEN_MINERAL", "压覆矿审查请示"),
    /** 林业审查请示 */
    FORESTRY("FORESTRY", "林业审查请示"),
    /** 文物审查请示 */
    CULTURAL_RELIC("CULTURAL_RELIC", "文物审查请示"),
    /** 军事审查请示 */
    MILITARY("MILITARY", "军事审查请示"),
    /** 水保审查请示 */
    WATER_SOIL_CONSERVATION("WATER_SOIL_CONSERVATION", "水保审查请示"),
    /** 用地审查请示 */
    LAND_USE("LAND_USE", "用地审查请示"),
    /** 环保审查请示 */
    ENVIRONMENT("ENVIRONMENT", "环保审查请示"),
    /** 前期工作开展请示 */
    EARLY_STAGE_WORK("EARLY_STAGE_WORK", "前期工作开展请示"),
    /** 安全审查请示 */
    SAFETY("SAFETY", "安全审查请示"),
    /** 土地等自然资源审查请示 */
    LAND_NATURAL_RESOURCE("LAND_NATURAL_RESOURCE", "土地等自然资源审查请示");

    /** 编码 */
    private final String code;
    /** 中文名称 */
    private final String desc;

    /**
     * 根据编码获取枚举
     *
     * @param code 编码
     * @return 枚举值，未匹配返回 null
     */
    public static CompetitiveAllocationDocTypeEnum getByCode(String code) {
        if (code == null) {
            return null;
        }
        for (CompetitiveAllocationDocTypeEnum value : values()) {
            if (value.getCode().equals(code)) {
                return value;
            }
        }
        return null;
    }

    /**
     * 获取全部编码列表
     *
     * @return 编码列表
     */
    public static List<String> getAllCodes() {
        return Arrays.stream(values())
                .map(CompetitiveAllocationDocTypeEnum::getCode)
                .collect(Collectors.toList());
    }
}
