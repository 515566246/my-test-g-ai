package com.green.cloud.ai.service.param;

import com.green.cloud.ai.api.dto.resp.report.CommonReportParamVO;
import com.green.cloud.ai.entity.AiProjectReport;
import com.green.cloud.ai.enums.report.ReportSourceTypeEnum;

/**
 * 可研报告公共参数提供者接口
 * 按报告来源类型路由，一次请求只走一个 provider
 */
public interface CommonReportParamProvider {

    /**
     * 是否支持该报告来源类型
     *
     * @param sourceType 报告来源类型
     * @return 是否支持
     */
    boolean support(ReportSourceTypeEnum sourceType);

    /**
     * 从参数源报告获取公共参数
     *
     * @param report 参数源报告（已校验 reportType = 可研报告）
     * @return 公共参数 VO
     * @throws Exception 获取失败时抛出，由调用方统一处理
     */
    CommonReportParamVO fetch(AiProjectReport report) throws Exception;
}
