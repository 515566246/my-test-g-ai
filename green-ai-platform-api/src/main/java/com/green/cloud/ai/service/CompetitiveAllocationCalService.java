package com.green.cloud.ai.service;

import com.green.cloud.ai.api.dto.req.CompetitiveAllocationCalReqDto;

import java.util.Map;

/**
 * @author: leigao
 * @Date: 2026/09/24
 * @Description:
 */
public interface CompetitiveAllocationCalService {

    Map<String, Object> calcCompetitiveAllocation(CompetitiveAllocationCalReqDto params);
    public Map<String, Object> calcSupportFiles(Long aiProjectId);
}
