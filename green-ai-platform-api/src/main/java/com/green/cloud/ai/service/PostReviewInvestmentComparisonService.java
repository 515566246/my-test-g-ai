package com.green.cloud.ai.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.green.cloud.ai.entity.PostReviewInvestmentComparison;

import java.util.List;

/**
 * 后评价项目资金投入对比 服务接口
 */
public interface PostReviewInvestmentComparisonService extends IService<PostReviewInvestmentComparison> {

    /**
     * 查询某后评价下的全部资金投入对比数据
     */
    List<PostReviewInvestmentComparison> listByPostReviewId(Long postReviewId);
}
