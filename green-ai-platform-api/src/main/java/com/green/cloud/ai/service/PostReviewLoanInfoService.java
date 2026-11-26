package com.green.cloud.ai.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.green.cloud.ai.entity.PostReviewLoanInfo;

import java.util.List;

/**
 * 后评价贷款合同明细 服务接口
 */
public interface PostReviewLoanInfoService extends IService<PostReviewLoanInfo> {

    /**
     * 查询某后评价下的全部贷款合同明细
     */
    List<PostReviewLoanInfo> listByPostReviewId(Long postReviewId);
}
