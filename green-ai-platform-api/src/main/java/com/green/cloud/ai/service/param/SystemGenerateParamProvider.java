package com.green.cloud.ai.service.param;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.green.cloud.ai.api.dto.resp.ReportParamResultDTO;
import com.green.cloud.ai.api.dto.resp.report.CommonReportParamVO;
import com.green.cloud.ai.domain.rpc.ReportSxResultApi;
import com.green.cloud.ai.entity.AiProjectReport;
import com.green.cloud.ai.entity.ProjectRelation;
import com.green.cloud.ai.enums.report.ReportSourceTypeEnum;
import com.green.cloud.ai.mapper.ProjectRelationMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 系统生成来源的公共参数提供者
 * 数据链路：ai_project_report.project_relation_id
 *          -> project_relation.report_project_id
 *          -> ReportSxResultApi#listReportParamResult
 */
@Slf4j
@Component
public class SystemGenerateParamProvider implements CommonReportParamProvider {

    /** 可研报告类型编码，对应 ReportTypeEnum.FEASIBILITY_STUDY */
    private static final String CAPACITY_KEY_TOTAL = "totalCapacityMw";
    private static final String CAPACITY_KEY_CURRENT = "currentCapacityMw";
    private static final String RATE_KEY = "capitalFinancialRate";
    private static final String UNIT_KEY = "declaringUnit";

    @Resource
    private ReportSxResultApi reportSxResultApi;

    @Resource
    private  ProjectRelationMapper projectRelationMapper;

    @Override
    public boolean support(ReportSourceTypeEnum sourceType) {
        return ReportSourceTypeEnum.SYSTEM_GENERATE == sourceType;
    }

    @Override
public CommonReportParamVO fetch(AiProjectReport report) throws Exception {
    Map<String, Object> parsed = parseToMap(report.getParsedDataJson());
    if (parsed != null && !parsed.isEmpty()) {
        return buildFromParsedData(report, parsed);
    }
    if (report.getProjectRelationId() == null) {
        throw new IllegalStateException("系统生成的可研报告缺少 project_relation_id 且 parsed_data_json 为空, reportId: "
                + report.getId());
    }
    ProjectRelation relation = projectRelationMapper.selectById(report.getProjectRelationId());
    if (relation == null || relation.getReportProjectId() == null) {
        throw new IllegalStateException("项目关联记录不存在或缺少可研项目ID, relationId: "
                + report.getProjectRelationId());
    }
    Long reportProjectId = relation.getReportProjectId();
    log.info("[公共参数-系统生成] parsed_data_json 为空, 兜底调用 ReportSxResultApi, "
            + "reportProjectId={}, reportId={}", reportProjectId, report.getId());
    List<ReportParamResultDTO> params = reportSxResultApi.listReportParamResult(reportProjectId).getCheckedData();
    Map<String, String> paramMap = new LinkedHashMap<>();
    List<CommonReportParamVO.ParamItemVO> rawParams = new ArrayList<>();
    if (CollUtil.isNotEmpty(params)) {
        for (ReportParamResultDTO dto : params) {
            if (dto != null && StrUtil.isNotBlank(dto.getParamName())) {
                paramMap.putIfAbsent(dto.getParamName(), dto.getContentData());
                rawParams.add(CommonReportParamVO.ParamItemVO.builder()
                        .paramName(dto.getParamName())
                        .paramValue(dto.getContentData())
                        .build());
            }
        }
    }
    BigDecimal totalCapacityMw = toBigDecimal(paramMap.get(CAPACITY_KEY_TOTAL));
    BigDecimal currentCapacityMw = toBigDecimal(paramMap.get(CAPACITY_KEY_CURRENT));
    BigDecimal rate = toBigDecimal(paramMap.get(RATE_KEY));
    String declaringUnit = paramMap.get(UNIT_KEY);
    Map<String, Object> extraParams = new LinkedHashMap<>();
    paramMap.forEach((k, v) -> {
        if (!CAPACITY_KEY_TOTAL.equals(k) && !CAPACITY_KEY_CURRENT.equals(k)
                && !RATE_KEY.equals(k) && !UNIT_KEY.equals(k)) {
            extraParams.put(k, v);
        }
    });
    return CommonReportParamVO.builder()
            .sourceReportId(report.getId())
            .sourceType(ReportSourceTypeEnum.SYSTEM_GENERATE.getCode())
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
            log.warn("[公共参数-系统生成] 参数值无法转为数字: {}", value);
            return null;
        }
    }

private CommonReportParamVO buildFromParsedData(AiProjectReport report, Map<String, Object> parsed) {
    BigDecimal totalCapacityMw = toBigDecimal(asString(parsed.get(CAPACITY_KEY_TOTAL)));
    BigDecimal currentCapacityMw = toBigDecimal(asString(parsed.get(CAPACITY_KEY_CURRENT)));
    BigDecimal rate = toBigDecimal(asString(parsed.get(RATE_KEY)));
    String declaringUnit = asString(parsed.get(UNIT_KEY));
    Map<String, Object> extraParams = new LinkedHashMap<>();
    List<CommonReportParamVO.ParamItemVO> rawParams = new ArrayList<>();
    parsed.forEach((k, v) -> {
        if (!CAPACITY_KEY_TOTAL.equals(k) && !CAPACITY_KEY_CURRENT.equals(k)
                && !RATE_KEY.equals(k) && !UNIT_KEY.equals(k)) {
            extraParams.put(k, v);
        }
        rawParams.add(CommonReportParamVO.ParamItemVO.builder()
                .paramName(k)
                .paramValue(v != null ? String.valueOf(v) : null)
                .build());
    });
    return CommonReportParamVO.builder()
            .sourceReportId(report.getId())
            .sourceType(ReportSourceTypeEnum.SYSTEM_GENERATE.getCode())
            .totalCapacityMw(totalCapacityMw)
            .currentCapacityMw(currentCapacityMw)
            .capitalFinancialRate(rate)
            .declaringUnit(declaringUnit)
            .extraParams(extraParams)
            .rawParams(rawParams)
            .build();
}

private Map<String, Object> parseToMap(Object json) {
    if (json == null) {
        return null;
    }
    if (json instanceof Map) {
        return (Map<String, Object>) json;
    }
    String text = String.valueOf(json);
    if (StrUtil.isBlank(text) || "null".equalsIgnoreCase(text.trim())) {
        return null;
    }
    try {
        return JSONUtil.parseObj(text);
    } catch (Exception e) {
        log.warn("[公共参数-系统生成] parsed_data_json 解析失败: {}",
                StrUtil.sub(text, 0, 200), e);
        return null;
    }
}

private String asString(Object value) {
    return value == null ? null : String.valueOf(value);
}
}
