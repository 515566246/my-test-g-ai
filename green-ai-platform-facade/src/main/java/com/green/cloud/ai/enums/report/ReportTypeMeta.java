package com.green.cloud.ai.enums.report;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * 报告类型元数据枚举
 * 携带每种报告类型的展示与行为配置，供 api 模块和前端共用。
 * 仅做元数据定义，不包含业务逻辑。
 */
@Getter
@AllArgsConstructor
public enum ReportTypeMeta {

    /** 可研报告：可终止计算、可作为公共参数源、支持生成与上传两种详情类型 */
    FEASIBILITY_STUDY_META(
            ReportTypeEnum.FEASIBILITY_STUDY,
            Arrays.asList("reportName", "reportType", "reportStatus", "sourceType", "capacityMw", "createTime"),
            Arrays.asList("GENERATED", "UPLOADED"),
            true,
            true,
            false,
            "FEASIBILITY_STUDY_HANDLER"),

    /** 项目建议书：可终止计算、可作为公共参数源、支持生成与上传两种详情类型 */
    PROJECT_PROPOSAL_META(
            ReportTypeEnum.PROJECT_PROPOSAL,
            Arrays.asList("reportName", "reportType", "reportStatus", "sourceType", "createTime"),
            Arrays.asList("GENERATED", "UPLOADED"),
            true,
            true,
            false,
            "PROJECT_PROPOSAL_HANDLER"),

    /** 风资源评估：生成时依赖公共参数，不可终止、不可作为参数源，仅系统生成 */
    WIND_RESOURCE_ASSESSMENT_META(
            ReportTypeEnum.WIND_RESOURCE_ASSESSMENT,
            Arrays.asList("reportName", "reportType", "reportStatus", "sourceType", "createTime"),
            Collections.singletonList("GENERATED"),
            false,
            false,
            true,
            "WIND_RESOURCE_ASSESSMENT_HANDLER"),

    /** 竞配申请文件：生成时依赖公共参数，不可终止、不可作为参数源，仅系统生成 */
    COMPETITIVE_ALLOCATION_META(
            ReportTypeEnum.COMPETITIVE_ALLOCATION,
            Arrays.asList("reportName", "reportType", "reportStatus", "sourceType", "docSubType", "createTime"),
            Collections.singletonList("GENERATED"),
            false,
            false,
            true,
            "COMPETITIVE_ALLOCATION_HANDLER"),

    /** 项目立项文件：生成时依赖公共参数，不可终止、不可作为参数源，仅系统生成 */
    PROJECT_INITIATION_META(
            ReportTypeEnum.PROJECT_INITIATION,
            Arrays.asList("reportName", "reportType", "reportStatus", "sourceType", "createTime"),
            Collections.singletonList("GENERATED"),
            false,
            false,
            true,
            "PROJECT_INITIATION_HANDLER"),

    /** 投资决策文件：生成时依赖公共参数，不可终止、不可作为参数源，仅系统生成 */
    INVESTMENT_DECISION_META(
            ReportTypeEnum.INVESTMENT_DECISION,
            Arrays.asList("reportName", "reportType", "reportStatus", "sourceType", "createTime"),
            Collections.singletonList("GENERATED"),
            false,
            false,
            true,
            "INVESTMENT_DECISION_HANDLER"),

    /** 投审会通知文件：生成时依赖公共参数，不可终止、不可作为参数源，仅系统生成 */
    INVESTMENT_REVIEW_NOTICE_META(
            ReportTypeEnum.INVESTMENT_REVIEW_NOTICE,
            Arrays.asList("reportName", "reportType", "reportStatus", "sourceType", "createTime"),
            Collections.singletonList("GENERATED"),
            false,
            false,
            true,
            "INVESTMENT_REVIEW_NOTICE_HANDLER"),

    /** 项目承诺书文件：生成时依赖公共参数，不可终止、不可作为参数源，仅系统生成 */
    PROJECT_COMMITMENT_META(
            ReportTypeEnum.PROJECT_COMMITMENT,
            Arrays.asList("reportName", "reportType", "reportStatus", "sourceType", "createTime"),
            Collections.singletonList("GENERATED"),
            false,
            false,
            true,
            "PROJECT_COMMITMENT_HANDLER"),

    /** 后评价报告：生成时依赖公共参数，不可终止、不可作为参数源，仅系统生成 */
    POST_EVALUATION_META(
            ReportTypeEnum.POST_EVALUATION,
            Arrays.asList("reportName", "reportType", "reportStatus", "sourceType", "createTime"),
            Collections.singletonList("GENERATED"),
            false,
            false,
            true,
            "POST_EVALUATION_HANDLER");

    /** 生成详情类型：系统生成 */
    public static final String DETAIL_TYPE_GENERATED = "GENERATED";
    /** 生成详情类型：上传解析 */
    public static final String DETAIL_TYPE_UPLOADED = "UPLOADED";
    /** 默认解析结果提取策略 key */
    public static final String DEFAULT_PARSE_RESULT_HANDLER_KEY = "DEFAULT_HANDLER";

    /** 对应的报告大类 */
    private final ReportTypeEnum reportType;
    /** 列表展示字段 key 列表 */
    private final List<String> listColumns;
    /** 支持的详情类型（GENERATED / UPLOADED） */
    private final List<String> supportDetailTypes;
    /** 是否可终止计算 */
    private final boolean canTerminate;
    /** 是否可作为公共参数源 */
    private final boolean canBeParamSource;
    /** 生成时是否依赖公共参数 */
    private final boolean needCommonParams;
    /** 解析结果提取策略 key */
    private final String parseResultHandlerKey;

    /**
     * 根据报告大类获取元数据
     *
     * @param reportType 报告大类
     * @return 元数据，未匹配返回 null
     */
    public static ReportTypeMeta getByReportType(ReportTypeEnum reportType) {
        if (reportType == null) {
            return null;
        }
        for (ReportTypeMeta value : values()) {
            if (value.getReportType() == reportType) {
                return value;
            }
        }
        return null;
    }

    /**
     * 根据报告大类编码获取元数据
     *
     * @param reportTypeCode 报告大类编码
     * @return 元数据，未匹配返回 null
     */
    public static ReportTypeMeta getByReportTypeCode(String reportTypeCode) {
        return getByReportType(ReportTypeEnum.getByCode(reportTypeCode));
    }
}
