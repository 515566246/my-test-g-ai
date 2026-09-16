package com.green.cloud.ai.api.dto.resp.report;

import com.green.cloud.ai.enums.report.ReportGenerateFormSchemaEnum;
import lombok.Builder;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 报告生成前表单 Schema VO
 */
@Data
@Builder
public class GenerateFormSchemaVO {

    /** 报告大类编码 */
    private String reportType;

    /** 报告大类中文名 */
    private String reportTypeDesc;

    /** 该类型是否支持系统生成（ReportTypeMeta.supportDetailTypes 含 GENERATED） */
    private Boolean supportGenerate;

    /** 表单字段定义列表 */
    @Builder.Default
    private List<ReportGenerateFormSchemaEnum.FormFieldDTO> fields = new ArrayList<>();
}
