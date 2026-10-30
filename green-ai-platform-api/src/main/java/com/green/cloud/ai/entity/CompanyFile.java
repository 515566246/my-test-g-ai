package com.green.cloud.ai.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.green.cloud.framework.mybatis.core.dataobject.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * <p>
 * 企业文件表
 * </p>
 *
 * @author glei
 */
@Getter
@Setter
@Accessors(chain = true)
@TableName(value = "company_file",autoResultMap = true)
@Schema(name = "CompanyFile", description = "企业文件实体")
public class CompanyFile extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    @Schema(description = "主键ID（自增）")
    private Long id;

    @Schema(description = "企业ID")
    private Long companyId;

    @Schema(description = "业务ID（关联具体业务记录）")
    private Long businessId;

    @Schema(description = "业务文件类型（大类型）：BASIC_INFO-基本信息、PROJECT_PERFORMANCE-项目业绩、TECHNICAL_CAPABILITY-技术能力、FINANCIAL_AUDIT-财务审计、DECLARATION_STATUS-申报情况",
            example = "BASIC_INFO")
    private String fileCategoryCode;

    @Schema(description = "小类型（具体文件类型，如：营业执照、审计报告等）")
    private Integer fileType;

    @Schema(description = "文件名称",  example = "营业执照.pdf")
    private String fileName;

    @Schema(description = "文件存储路径", example = "/uploads/2026/08/29/xxx.pdf")
    private String filePath;

    @Schema(description = "文件扩展名（如：pdf、doc、jpg等）", example = "pdf")
    private String fileSuffix;

    @Schema(description = "备注")
    private String remark;
}