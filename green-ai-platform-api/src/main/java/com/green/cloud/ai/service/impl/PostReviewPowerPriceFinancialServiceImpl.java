package com.green.cloud.ai.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.green.cloud.ai.entity.PostReviewPowerPriceFinancial;
import com.green.cloud.ai.mapper.PostReviewPowerPriceFinancialMapper;
import com.green.cloud.ai.service.PostReviewPowerPriceFinancialService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 后评价项目电量电价（财务报表） 服务实现类
 */
@Slf4j
@Service
public class PostReviewPowerPriceFinancialServiceImpl extends ServiceImpl<PostReviewPowerPriceFinancialMapper, PostReviewPowerPriceFinancial>
        implements PostReviewPowerPriceFinancialService {

    @Override
    public List<PostReviewPowerPriceFinancial> listByPostReviewId(Long postReviewId) {
        return list(new LambdaQueryWrapper<PostReviewPowerPriceFinancial>()
                .eq(PostReviewPowerPriceFinancial::getPostReviewId, postReviewId)
                .orderByAsc(PostReviewPowerPriceFinancial::getId));
    }
}
