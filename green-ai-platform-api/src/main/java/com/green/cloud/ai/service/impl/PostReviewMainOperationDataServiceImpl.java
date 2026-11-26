package com.green.cloud.ai.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.green.cloud.ai.entity.PostReviewMainOperationData;
import com.green.cloud.ai.mapper.PostReviewMainOperationDataMapper;
import com.green.cloud.ai.service.PostReviewMainOperationDataService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 后评价项目主要经营数据 服务实现类
 */
@Slf4j
@Service
public class PostReviewMainOperationDataServiceImpl extends ServiceImpl<PostReviewMainOperationDataMapper, PostReviewMainOperationData>
        implements PostReviewMainOperationDataService {

    @Override
    public List<PostReviewMainOperationData> listByPostReviewId(Long postReviewId) {
        return list(new LambdaQueryWrapper<PostReviewMainOperationData>()
                .eq(PostReviewMainOperationData::getPostReviewId, postReviewId)
                .orderByAsc(PostReviewMainOperationData::getId));
    }
}
