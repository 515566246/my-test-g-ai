package com.green.cloud.ai.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.green.cloud.ai.entity.PostReviewTotalCostComparison;
import com.green.cloud.ai.mapper.PostReviewTotalCostComparisonMapper;
import com.green.cloud.ai.service.PostReviewTotalCostComparisonService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 后评价项目总成本费用对比 服务实现类
 */
@Slf4j
@Service
public class PostReviewTotalCostComparisonServiceImpl extends ServiceImpl<PostReviewTotalCostComparisonMapper, PostReviewTotalCostComparison>
        implements PostReviewTotalCostComparisonService {

    @Override
    public List<PostReviewTotalCostComparison> listByPostReviewId(Long postReviewId) {
        return list(new LambdaQueryWrapper<PostReviewTotalCostComparison>()
                .eq(PostReviewTotalCostComparison::getPostReviewId, postReviewId)
                .orderByAsc(PostReviewTotalCostComparison::getId));
    }
}
