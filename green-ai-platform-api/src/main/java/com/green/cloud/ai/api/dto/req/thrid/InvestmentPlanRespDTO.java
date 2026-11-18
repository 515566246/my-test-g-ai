package com.green.cloud.ai.api.dto.req.thrid;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 投资计划响应 DTO
 */
@Data
public class InvestmentPlanRespDTO {
    
    private List<ConsumptionAssistance> consumptionAssistances;
    private List<InvestmentPlan> investmentPlans;
    private List<AssistanceProject> assistanceProjects;

    @Data
    public static class ConsumptionAssistance {
        private String year;
        private String unitName;
        private BigDecimal plan;
        private BigDecimal  targetedAssistancePlan;
        private BigDecimal  completionValue;
        private String remark;
        private BigDecimal  completionRate;
    }

    @Data
    public static class InvestmentPlan {
        private String yearAndMonth;
        private String constructionInvestment;
        private String investmentPlan;
        private String investmentPlanCompletion;
        private String completionRate;
    }

    @Data
    public static class AssistanceProject {
        private String year;
        private String projectUnit;
        private String projectName;
        private String taskSource;
        private String projectType;
        private BigDecimal fundingPlan;
        private String implementationSite;
        private String implementationContent;
        private String remark;
        private BigDecimal completionStatus;
        private BigDecimal completionRate;
    }
}