package com.green.cloud.ai.service.postReport.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum PostReportStageEnum {

    SCADA_LOAD(1, "加载原始SCADA数据"),
    TRUNCATE_CLEAN(2, "截取完整年并清洗"),
    DEVICE_CURVE(3, "获取机型功率曲线"),
    MESOSCALE_GENERATE(4, "生成中尺度文件"),
    MESOSCALE_ANALYZE(5, "分析中尺度数据"),
    CALC_COLUMNS(6, "计算理论功率/修正风速/修正功率"),
    GENERATION_STAT(7, "统计发电量"),
    CURVE_TABLE(8, "生成功率曲线表");

    private final int code;
    private final String desc;

    public static PostReportStageEnum getByCode(int code) {
        for (PostReportStageEnum e : values()) {
            if (e.code == code) {
                return e;
            }
        }
        return null;
    }
}