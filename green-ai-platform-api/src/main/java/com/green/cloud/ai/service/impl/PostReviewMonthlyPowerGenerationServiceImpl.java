package com.green.cloud.ai.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.green.cloud.ai.entity.PostReviewMonthlyPowerGeneration;
import com.green.cloud.ai.mapper.PostReviewMonthlyPowerGenerationMapper;
import com.green.cloud.ai.service.PostReviewMonthlyPowerGenerationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 后评价场区月发电量 服务实现类
 */
@Slf4j
@Service
public class PostReviewMonthlyPowerGenerationServiceImpl extends ServiceImpl<PostReviewMonthlyPowerGenerationMapper, PostReviewMonthlyPowerGeneration>
        implements PostReviewMonthlyPowerGenerationService {

    @Override
    public List<PostReviewMonthlyPowerGeneration> listByPostReviewId(Long postReviewId) {
        return list(new LambdaQueryWrapper<PostReviewMonthlyPowerGeneration>()
                .eq(PostReviewMonthlyPowerGeneration::getPostReviewId, postReviewId)
                .orderByAsc(PostReviewMonthlyPowerGeneration::getStatMonth));
    }
}
