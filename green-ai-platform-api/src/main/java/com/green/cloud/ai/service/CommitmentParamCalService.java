package com.green.cloud.ai.service;

import com.green.cloud.ai.api.dto.req.CommitmentCalReqDto;

import java.util.Map;

/**
 * @author: leigao
 * @Date: 2026/09/24
 * @Description:
 */
public interface CommitmentParamCalService {
    /**
     * 项目承诺书文件 - 参数计算
     *
     * @param params
     * @return
     */
    Map<String, Object> calcProjectCommitment(CommitmentCalReqDto params);

}
