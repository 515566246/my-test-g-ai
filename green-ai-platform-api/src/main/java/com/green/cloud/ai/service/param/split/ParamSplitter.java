package com.green.cloud.ai.service.param.split;

import java.util.Map;

/**
 * 参数拆分器
 * <p>
 * 仅系统生成报告（SYSTEM_GENERATE）场景使用。
 * 将大参数拆成小参数，一次成型，不再重算。
 */
public interface ParamSplitter {

    /**
     * 支持的报告类型（对应 ReportTypeEnum.getCode()）
     */
    String supportReportType();

    /**
     * 执行拆分
     *
     * @param sourceParams 已有参数（平铺 K-V）
     * @return 拆分出的新参数 K-V（会被追加到 parse_result_json 中）
     */
    Map<String, Object> split(Map<String, Object> sourceParams);
}