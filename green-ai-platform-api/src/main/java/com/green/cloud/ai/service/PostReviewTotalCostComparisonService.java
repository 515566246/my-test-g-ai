package com.green.cloud.ai.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.green.cloud.ai.entity.PostReviewTotalCostComparison;

import java.util.List;

/**
 * 后评价项目总成本费用对比 服务接口
 */
public interface PostReviewTotalCostComparisonService extends IService<PostReviewTotalCostComparison> {

    /**
     * 查询某后评价下的全部总成本费用对比数据
     */
    List<PostReviewTotalCostComparison> listByPostReviewId(Long postReviewId);
}
