package com.green.cloud.ai.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.green.cloud.ai.entity.PostReviewInvestmentComparison;
import com.green.cloud.ai.mapper.PostReviewInvestmentComparisonMapper;
import com.green.cloud.ai.service.PostReviewInvestmentComparisonService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 后评价项目资金投入对比 服务实现类
 */
@Slf4j
@Service
public class PostReviewInvestmentComparisonServiceImpl extends ServiceImpl<PostReviewInvestmentComparisonMapper, PostReviewInvestmentComparison>
        implements PostReviewInvestmentComparisonService {

    @Override
    public List<PostReviewInvestmentComparison> listByPostReviewId(Long postReviewId) {
        return list(new LambdaQueryWrapper<PostReviewInvestmentComparison>()
                .eq(PostReviewInvestmentComparison::getPostReviewId, postReviewId)
                .orderByAsc(PostReviewInvestmentComparison::getId));
    }
}
