package com.green.cloud.ai.service.param.process;

import java.util.Map;

/**
 * 报告参数处理统一入口
 * <p>
 * 全项目唯一负责写 parse_result_json 与 parsed_data_json 的 Service。
 * 拆分（仅系统生成场景）、组合（两场景共用）都通过这里编排。
 */
public interface ReportParamProcessService {

    /**
     * 统一处理入口
     *
     * @param reportId 报告ID
     * @param trigger  触发点
     */
    void process(Long reportId, ProcessTrigger trigger);

    /**
     * 读取当前生效的业务参数（下游唯一读取点）
     * parsed_data_json 为空时兜底触发一次 GENERATE_BEFORE
     *
     * @param reportId 报告ID
     * @return 平铺 K-V 参数
     */
    Map<String, Object> getEffectiveParams(Long reportId);

    /**
     * 用户编辑小参数（仅上传解析场景），写入后触发重新组合
     *
     * @param reportId 报告ID
     * @param editedKv 用户编辑的 K-V（同 key 覆盖）
     */
    void editSmallParams(Long reportId, Map<String, Object> editedKv);
}