package com.green.cloud.ai.service.param.combine;

import java.util.List;
import java.util.Map;

/**
 * 单条参数组合规则
 * <p>
 * 两场景（系统生成 / 上传解析）共用。
 * 规则只关心"给我这些小参数，算出这些新参数"，不关心小参数来源。
 */
public interface ParamCombineRule {

    /**
     * 规则唯一标识
     */
    String ruleKey();

    /**
     * 适用报告类型（ReportTypeEnum.getCode()）
     */
    List<String> supportReportTypes();

    /**
     * 依赖的参数 key，全部存在才执行
     */
    List<String> requiredKeys();

    /**
     * 产出的参数 key
     */
    List<String> produceKeys();

    /**
     * 执行组合
     *
     * @param smallParams 完整小参数（平铺 K-V）
     * @param context     上下文
     * @return 组合出的新参数 K-V（只含新增，会合并到 parse_result_json）
     */
    Map<String, Object> apply(Map<String, Object> smallParams, CombineContext context);
}