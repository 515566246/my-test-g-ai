package com.green.cloud.ai.service;

import java.util.Map;

/**
 * @author: leigao
 * @Date: 2026/09/24
 * @Description:
 */
public interface IntelligentReviewParamCalcService {

    Map<String, Object> calcIntelligentReview(Long aiProjectId, String reviewProjectId);

}
