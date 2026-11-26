package com.green.cloud.ai.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.green.cloud.ai.entity.PostReviewPowerPrice;
import com.green.cloud.ai.mapper.PostReviewPowerPriceMapper;
import com.green.cloud.ai.service.PostReviewPowerPriceService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 后评价项目电量电价 服务实现类
 */
@Slf4j
@Service
public class PostReviewPowerPriceServiceImpl extends ServiceImpl<PostReviewPowerPriceMapper, PostReviewPowerPrice>
        implements PostReviewPowerPriceService {

    @Override
    public List<PostReviewPowerPrice> listByPostReviewId(Long postReviewId) {
        return list(new LambdaQueryWrapper<PostReviewPowerPrice>()
                .eq(PostReviewPowerPrice::getPostReviewId, postReviewId)
                .orderByAsc(PostReviewPowerPrice::getId));
    }
}
