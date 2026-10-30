package com.green.cloud.ai.enums.geography;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 地质资料板块类别枚举
 */
@Getter
@AllArgsConstructor
public enum GeologyDataCategoryEnum {

    TERRAIN("TERRAIN", "地形信息"),
    WIND("WIND", "测风信息"),
    ENVIRONMENT("ENVIRONMENT", "环保数据"),
    WATER_CONSERVANCY("WATER_CONSERVANCY", "水保数据"),
    ACCESS_REPORT_INFO("ACCESS_REPORT_INFO", "接入报告信息"),
    VERIFICATION("VERIFICATION", "核查信息");

    private final String category;
    private final String desc;

    public static GeologyDataCategoryEnum of(String category) {
        for (GeologyDataCategoryEnum item : values()) {
            if (item.getCategory().equals(category)) {
                return item;
            }
        }
        return null;
    }
}
