package com.green.cloud.ai.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.green.cloud.framework.mybatis.core.dataobject.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.time.LocalDate;

/**
 * <p>
 * 技术能力-科研项目业绩表
 * </p>
 *
 * @author glei
 */
@Getter
@Setter
@Accessors(chain = true)
@TableName(value = "company_tech_research", autoResultMap = true)
@Schema(name = "CompanyTechResearch", description = "技术能力实体")
public class CompanyTechResearch extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "企业ID（业务编码）")
    private Long companyId;

    @Schema(description = "项目名称")
    private String projectName;

    @Schema(description = "类型（1国家重点研发计划/2省部级项目/3企业自主研发）")
    private Integer projectType;

    @Schema(description = "研究单位")
    private String researchUnit;

    @Schema(description = "科研开始时间")
    private LocalDate researchStartDate;

    @Schema(description = "科研结束时间")
    private LocalDate researchEndDate;

    @Schema(description = "结题验收意见出具时间")
    private LocalDate acceptanceOpinionDate;

    @Schema(description = "成果完成单位与竞配申报单位的关系")
    private String achievementRelation;

    @Schema(description = "取得日期")
    private LocalDate achievementDate;

    @Schema(description = "项目简介/备注")
    private String projectDescription;

}