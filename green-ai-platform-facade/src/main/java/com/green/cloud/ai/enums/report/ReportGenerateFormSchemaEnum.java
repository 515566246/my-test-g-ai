package com.green.cloud.ai.enums.report;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * 报告生成前表单 Schema 枚举
 * 与 ReportTypeMeta 按 reportType 关联，供前端动态渲染生成表单
 */
public enum ReportGenerateFormSchemaEnum {

    /** 可研报告生成表单 */
    FEASIBILITY_STUDY("FEASIBILITY_STUDY", Arrays.asList(
            FormFieldDTO.builder().key("projectCapacityMw").label("装机容量(MW)")
                    .fieldType("NUMBER").required(true).defaultValue("50").build(),
            FormFieldDTO.builder().key("turbineCount").label("风机台数")
                    .fieldType("NUMBER").required(true).defaultValue(null).build(),
            FormFieldDTO.builder().key("hubHeight").label("轮毂高度(m)")
                    .fieldType("SELECT").required(false).defaultValue("140")
                    .options(Arrays.asList("110", "120", "140", "160")).build())),

    /** 项目建议书生成表单 */
    PROJECT_PROPOSAL("PROJECT_PROPOSAL", Arrays.asList(
            FormFieldDTO.builder().key("projectName").label("项目名称")
                    .fieldType("STRING").required(true).defaultValue(null).build(),
            FormFieldDTO.builder().key("investYear").label("投资年度")
                    .fieldType("STRING").required(false).defaultValue(null).build())),

    /** 风资源评估生成表单 */
    WIND_RESOURCE_ASSESSMENT("WIND_RESOURCE_ASSESSMENT", Arrays.asList(
            FormFieldDTO.builder().key("measureTowerCode").label("测风塔编号")
                    .fieldType("STRING").required(true).defaultValue(null).build(),
            FormFieldDTO.builder().key("analysisPeriodMonths").label("分析周期(月)")
                    .fieldType("NUMBER").required(false).defaultValue("12").build())),

    /** 竞配申请文件生成表单 */
    COMPETITIVE_ALLOCATION("COMPETITIVE_ALLOCATION", Arrays.asList(
            FormFieldDTO.builder().key("docSubType").label("申请文件子类型")
                    .fieldType("SELECT").required(true).defaultValue(null)
                    .options(Arrays.asList("OVERBURDEN_MINERAL", "FORESTRY", "CULTURAL_RELIC", "MILITARY",
                            "WATER_SOIL_CONSERVATION", "LAND_USE", "ENVIRONMENT",
                            "EARLY_STAGE_WORK", "SAFETY", "LAND_NATURAL_RESOURCE")).build(),
            FormFieldDTO.builder().key("reviewYear").label("审查年度")
                    .fieldType("STRING").required(false).defaultValue(null).build()));

    /** 表单字段定义 */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @lombok.Builder
    public static class FormFieldDTO {

        /** 字段 key，对应生成任务 params 中的键 */
        private String key;

        /** 字段中文名 */
        private String label;

        /** 字段类型：STRING / NUMBER / DATE / SELECT */
        private String fieldType;

        /** 是否必填 */
        private Boolean required;

        /** 默认值 */
        private String defaultValue;

        /** SELECT 类型的可选项 */
        private List<String> options;
    }

    /** 对应报告大类编码 */
    private final String reportType;

    /** 表单字段定义列表 */
    private final List<FormFieldDTO> fields;

    ReportGenerateFormSchemaEnum(String reportType, List<FormFieldDTO> fields) {
        this.reportType = reportType;
        this.fields = fields;
    }

    public String getReportType() {
        return reportType;
    }

    public List<FormFieldDTO> getFields() {
        return fields;
    }

    /**
     * 按报告大类获取表单字段定义，未配置的类型返回空列表
     *
     * @param reportType 报告大类编码
     * @return 字段定义列表，不会为 null
     */
    public static List<FormFieldDTO> getFields(String reportType) {
        for (ReportGenerateFormSchemaEnum value : values()) {
            if (value.reportType.equals(reportType)) {
                return value.fields;
            }
        }
        return Collections.emptyList();
    }
}
