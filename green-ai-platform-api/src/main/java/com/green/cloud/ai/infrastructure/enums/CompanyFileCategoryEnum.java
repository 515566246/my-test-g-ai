package com.green.cloud.ai.infrastructure.enums;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 文件分类枚举
 * 对应前端标签页：基本信息、项目业绩、技术能力、财务审计、申报情况
 */
public enum CompanyFileCategoryEnum {
    
    /**
     * 基本信息
     */
    BASIC_INFO("BASIC_INFO", "基本信息", 1),
    
    /**
     * 项目业绩
     */
    PROJECT_PERFORMANCE("PROJECT_PERFORMANCE", "项目业绩", 2),
    
    /**
     * 技术能力
     */
    TECHNICAL_CAPABILITY("TECHNICAL_CAPABILITY", "技术能力", 3),
    
    /**
     * 财务审计
     */
    FINANCIAL_AUDIT("FINANCIAL_AUDIT", "财务审计", 4),
    
    /**
     * 申报情况
     */
    DECLARATION_STATUS("DECLARATION_STATUS", "申报情况", 5);
    
    /**
     * 编码
     */
    private final String code;
    
    /**
     * 名称
     */
    private final String name;
    
    /**
     * 排序序号
     */
    private final Integer sortOrder;

    CompanyFileCategoryEnum(String code, String name, Integer sortOrder) {
        this.code = code;
        this.name = name;
        this.sortOrder = sortOrder;
    }
    
    public String getCode() {
        return code;
    }
    
    public String getName() {
        return name;
    }
    
    public Integer getSortOrder() {
        return sortOrder;
    }
    
    /**
     * 根据编码获取枚举
     *
     * @param code 编码
     * @return 枚举对象，未找到返回null
     */
    public static CompanyFileCategoryEnum getByCode(String code) {
        if (code == null) {
            return null;
        }
        for (CompanyFileCategoryEnum category : values()) {
            if (category.getCode().equals(code)) {
                return category;
            }
        }
        return null;
    }
    
    /**
     * 根据名称获取枚举
     *
     * @param name 名称
     * @return 枚举对象，未找到返回null
     */
    public static CompanyFileCategoryEnum getByName(String name) {
        if (name == null) {
            return null;
        }
        for (CompanyFileCategoryEnum category : values()) {
            if (category.getName().equals(name)) {
                return category;
            }
        }
        return null;
    }
    
    /**
     * 校验编码是否有效
     *
     * @param code 编码
     * @return true-有效，false-无效
     */
    public static boolean isValidCode(String code) {
        return getByCode(code) != null;
    }
    
    /**
     * 获取所有编码列表
     *
     * @return 编码列表
     */
    public static List<String> getAllCodes() {
        return Arrays.stream(values())
                .map(CompanyFileCategoryEnum::getCode)
                .collect(Collectors.toList());
    }
    
    /**
     * 获取所有名称列表
     *
     * @return 名称列表
     */
    public static List<String> getAllNames() {
        return Arrays.stream(values())
                .map(CompanyFileCategoryEnum::getName)
                .collect(Collectors.toList());
    }
    
    /**
     * 获取所有枚举选项（用于下拉框）
     *
     * @return 选项列表
     */
    public static List<Map<String, Object>> getOptions() {
        return Arrays.stream(values())
                .map(category -> {
                    Map<String, Object> option = new HashMap<>();
                    option.put("label", category.getName());
                    option.put("value", category.getCode());
                    option.put("sortOrder", category.getSortOrder());
                    return option;
                })
                .collect(Collectors.toList());
    }
}