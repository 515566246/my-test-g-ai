package com.green.cloud.ai.enums.geography;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 地质资料文件类型标签枚举（对应页面条目上的标签徽章）
 * 后续新增标签在此扩展，前端通过 /api/aiProjectGeologyInfo/listFileTypeTags 获取
 */
@Getter
@AllArgsConstructor
public enum GeologyFileTypeTagEnum {

    // 地形信息
    GEOLOGY_REPORT("GEOLOGY_REPORT", "地勘报告", GeologyDataCategoryEnum.TERRAIN),
    SITE_TERRAIN_MAP("SITE_TERRAIN_MAP", "场区地形图", GeologyDataCategoryEnum.TERRAIN),

    // 测风信息
    WIND_TOWER("WIND_TOWER", "测风塔", GeologyDataCategoryEnum.WIND),
    WIND_TOWER_IMAGE("WIND_TOWER_IMAGE", "测风塔图片", GeologyDataCategoryEnum.WIND),
    ERA5_DATA("ERA5_DATA", "ERA5数据", GeologyDataCategoryEnum.WIND),
    WEATHER_STATION("WEATHER_STATION", "气象站数据", GeologyDataCategoryEnum.WIND),

    // 环保数据
    EIA_REPORT("EIA_REPORT", "环评报告", GeologyDataCategoryEnum.ENVIRONMENT),

    // 水保数据
    SOIL_WATER_REPORT("SOIL_WATER_REPORT", "水保报告", GeologyDataCategoryEnum.WATER_CONSERVANCY),
    // 核查文件
    VERIFICATION_FIlE("VERIFICATION_FIlE", "核查文件", GeologyDataCategoryEnum.VERIFICATION),

    ACCESS_REPORT("ACCESS_REPORT", "接入报告", GeologyDataCategoryEnum.VERIFICATION),
    ;

    /** 标签编码(落库值) */
    private final String tag;
    /** 标签展示名 */
    private final String desc;
    /** 所属板块类别 */
    private final GeologyDataCategoryEnum dataCategory;

    public static GeologyFileTypeTagEnum of(String tag) {
        for (GeologyFileTypeTagEnum item : values()) {
            if (item.getTag().equals(tag)) {
                return item;
            }
        }
        return null;
    }
}
