package com.green.cloud.ai.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.green.cloud.ai.entity.PostReviewFinancialEvaluationBaseData;
import com.green.cloud.ai.mapper.PostReviewFinancialEvaluationBaseDataMapper;
import com.green.cloud.ai.service.PostReviewFinancialEvaluationBaseDataService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 后评价财务评价基础数据 服务实现类
 */
@Slf4j
@Service
public class PostReviewFinancialEvaluationBaseDataServiceImpl extends ServiceImpl<PostReviewFinancialEvaluationBaseDataMapper, PostReviewFinancialEvaluationBaseData>
        implements PostReviewFinancialEvaluationBaseDataService {

    @Override
    public List<PostReviewFinancialEvaluationBaseData> listByPostReviewId(Long postReviewId) {
        return list(new LambdaQueryWrapper<PostReviewFinancialEvaluationBaseData>()
                .eq(PostReviewFinancialEvaluationBaseData::getPostReviewId, postReviewId)
                .orderByAsc(PostReviewFinancialEvaluationBaseData::getId));
    }
}
