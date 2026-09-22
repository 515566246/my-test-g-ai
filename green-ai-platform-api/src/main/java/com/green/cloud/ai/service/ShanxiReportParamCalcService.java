package com.green.cloud.ai.service;

import java.util.Map;

public interface ShanxiReportParamCalcService {

    Map<String, Object> calcInvestDecision(Long aiProjectId);

    Map<String, Object> calcProjectCommitment(Long aiProjectId);

    Map<String, Object> calcIntelligentReview(Long aiProjectId);

    Map<String, Object> calcCompetitiveAllocation(Long aiProjectId);

    Map<String, Object> calcEnterpriseInfo(Long enterpriseId);
}