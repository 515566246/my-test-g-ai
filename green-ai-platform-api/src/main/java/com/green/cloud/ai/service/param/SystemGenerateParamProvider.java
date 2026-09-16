package com.green.cloud.ai.service.param;

import cn.hutool.core.util.StrUtil;
import com.green.cloud.ai.api.dto.resp.ReportParamResultDTO;
import com.green.cloud.ai.api.dto.resp.report.CommonReportParamVO;
import com.green.cloud.ai.domain.rpc.ReportSxResultApi;
import com.green.cloud.ai.entity.AiProjectReport;
import com.green.cloud.ai.entity.ProjectRelation;
import com.green.cloud.ai.enums.report.ReportSourceTypeEnum;
import com.green.cloud.ai.service.ProjectRelationService;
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
    private ProjectRelationService projectRelationService;

    @Override
    public boolean support(ReportSourceTypeEnum sourceType) {
        return ReportSourceTypeEnum.SYSTEM_GENERATE == sourceType;
    }

    @Override
    public CommonReportParamVO fetch(AiProjectReport report) throws Exception {
        if (report.getProjectRelationId() == null) {
            throw new IllegalStateException("系统生成的可研报告缺少 project_relation_id, reportId: " + report.getId());
        }
        ProjectRelation relation = projectRelationService.getProjectRelation(report.getProjectRelationId());
        if (relation == null || relation.getReportProjectId() == null) {
            throw new IllegalStateException("项目关联记录不存在或缺少可研项目ID, relationId: " + report.getProjectRelationId());
        }
        Long reportProjectId = relation.getReportProjectId();
        log.info("[公共参数-系统生成] 调用 ReportSxResultApi, reportProjectId={}, reportId={}", reportProjectId, report.getId());
        List<ReportParamResultDTO> params = reportSxResultApi.listReportParamResult(reportProjectId).getCheckedData();
        if (params == null) {
            params = new ArrayList<>();
        }

        // 从参数列表中提取关键字段
        Map<String, String> paramMap = new LinkedHashMap<>();
        for (ReportParamResultDTO dto : params) {
            if (dto != null && StrUtil.isNotBlank(dto.getParamName())) {
                paramMap.putIfAbsent(dto.getParamName(), dto.getContentData());
            }
        }
        BigDecimal totalCapacityMw = toBigDecimal(paramMap.get(CAPACITY_KEY_TOTAL));
        BigDecimal currentCapacityMw = toBigDecimal(paramMap.get(CAPACITY_KEY_CURRENT));
        BigDecimal rate = toBigDecimal(paramMap.get(RATE_KEY));
        String declaringUnit = paramMap.get(UNIT_KEY);

        // 其他公共参数（排除已提取的四个关键 key）
        Map<String, Object> extraParams = new LinkedHashMap<>();
        paramMap.forEach((k, v) -> {
            if (!CAPACITY_KEY_TOTAL.equals(k) && !CAPACITY_KEY_CURRENT.equals(k)
                    && !RATE_KEY.equals(k) && !UNIT_KEY.equals(k)) {
                extraParams.put(k, v);
            }
        });

        List<CommonReportParamVO.ParamItemVO> rawParams = new ArrayList<>();
        for (ReportParamResultDTO dto : params) {
            if (dto != null) {
                rawParams.add(CommonReportParamVO.ParamItemVO.builder()
                        .paramName(dto.getParamName())
                        .paramValue(dto.getContentData())
                        .build());
            }
        }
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
}
