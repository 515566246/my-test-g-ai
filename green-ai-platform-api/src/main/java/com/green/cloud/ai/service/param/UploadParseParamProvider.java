package com.green.cloud.ai.service.param;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.green.cloud.ai.api.dto.resp.report.CommonReportParamVO;
import com.green.cloud.ai.entity.AiProjectReport;
import com.green.cloud.ai.enums.report.ReportSourceTypeEnum;
import com.green.cloud.framework.common.exception.ServiceException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 上传解析来源的公共参数提供者
 * 数据链路：ai_project_report.parsed_data_json
 */
@Slf4j
@Component
public class UploadParseParamProvider implements CommonReportParamProvider {

    private static final String CAPACITY_KEY_TOTAL = "totalCapacityMw";
    private static final String CAPACITY_KEY_CURRENT = "currentCapacityMw";
    private static final String RATE_KEY = "capitalFinancialRate";
    private static final String UNIT_KEY = "declaringUnit";

    @Override
    public boolean support(ReportSourceTypeEnum sourceType) {
        return ReportSourceTypeEnum.UPLOAD_PARSE == sourceType;
    }

    @Override
    @SuppressWarnings("unchecked")
    public CommonReportParamVO fetch(AiProjectReport report) throws Exception {
        Object parseResultJson = report.getParseResultJson();
        if (parseResultJson == null || StrUtil.isBlank(String.valueOf(parseResultJson))) {
            throw new ServiceException(400, "上传解析的可研报告缺少 parsed_data_json, reportId: " + report.getId());
        }
        JSONObject parsed;
        if (parseResultJson instanceof Map) {
            parsed = new JSONObject((Map<String, Object>) parseResultJson);
        } else {
            parsed = JSONUtil.parseObj(String.valueOf(parseResultJson));
        }

        BigDecimal totalCapacityMw = toBigDecimal(parsed.getStr(CAPACITY_KEY_TOTAL, null));
        BigDecimal currentCapacityMw = toBigDecimal(parsed.getStr(CAPACITY_KEY_CURRENT, null));
        BigDecimal rate = toBigDecimal(parsed.getStr(RATE_KEY, null));
        String declaringUnit = parsed.getStr(UNIT_KEY, null);

        // 其他公共参数（排除已提取的四个关键 key）
        Map<String, Object> extraParams = new LinkedHashMap<>();
        for (String key : parsed.keySet()) {
            if (!CAPACITY_KEY_TOTAL.equals(key) && !CAPACITY_KEY_CURRENT.equals(key)
                    && !RATE_KEY.equals(key) && !UNIT_KEY.equals(key)) {
                extraParams.put(key, parsed.get(key));
            }
        }

        List<CommonReportParamVO.ParamItemVO> rawParams = new ArrayList<>();
        for (String key : parsed.keySet()) {
            Object value = parsed.get(key);
            rawParams.add(CommonReportParamVO.ParamItemVO.builder()
                    .paramName(key)
                    .paramValue(value != null ? String.valueOf(value) : null)
                    .build());
        }
        return CommonReportParamVO.builder()
                .sourceReportId(report.getId())
                .sourceType(ReportSourceTypeEnum.UPLOAD_PARSE.getCode())
                .totalCapacityMw(totalCapacityMw)
                .currentCapacityMw(currentCapacityMw)
                .capitalFinancialRate(rate)
                .declaringUnit(declaringUnit)
                .extraParams(extraParams)
                .rawParams(rawParams)
                .build();
    }

    private BigDecimal toBigDecimal(String value) {
        if (StrUtil.isBlank(value)) {
            return null;
        }
        try {
            return new BigDecimal(value.trim());
        } catch (NumberFormatException e) {
            log.warn("[公共参数-上传解析] 参数值无法转为数字: {}", value);
            return null;
        }
    }
}
