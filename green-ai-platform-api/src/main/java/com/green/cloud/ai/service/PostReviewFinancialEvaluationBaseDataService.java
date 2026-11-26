package com.green.cloud.ai.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.green.cloud.ai.entity.PostReviewFinancialEvaluationBaseData;

import java.util.List;

/**
 * 后评价财务评价基础数据 服务接口
 */
public interface PostReviewFinancialEvaluationBaseDataService extends IService<PostReviewFinancialEvaluationBaseData> {

    /**
     * 查询某后评价下的全部财务评价基础数据
     */
    List<PostReviewFinancialEvaluationBaseData> listByPostReviewId(Long postReviewId);
}
