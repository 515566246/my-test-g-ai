package com.green.cloud.ai.service.param.process;

/**
 * 参数处理触发点
 * <p>
 * SYNC_COMPLETE   系统生成报告同步完成后触发（执行 拆分 + 组合）
 * PARSE_COMPLETE  上传报告解析成功后触发（只执行 组合）
 * USER_EDIT       用户编辑小参数后触发（只执行 组合，重算组合参数）
 * GENERATE_BEFORE 生成其他报告前兜底触发（确保 parsed_data_json 最新）
 */
public enum ProcessTrigger {
    SYNC_COMPLETE,
    PARSE_COMPLETE,
    USER_EDIT,
    GENERATE_BEFORE
}