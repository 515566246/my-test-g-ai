package com.green.cloud.ai.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.green.cloud.ai.entity.PostReviewCompletionSettlementReport;
import com.green.cloud.ai.mapper.PostReviewCompletionSettlementReportMapper;
import com.green.cloud.ai.service.PostReviewCompletionSettlementReportService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 后评价竣工结算总表 服务实现类
 */
@Slf4j
@Service
public class PostReviewCompletionSettlementReportServiceImpl extends ServiceImpl<PostReviewCompletionSettlementReportMapper, PostReviewCompletionSettlementReport>
        implements PostReviewCompletionSettlementReportService {

    @Override
    public List<PostReviewCompletionSettlementReport> listByPostReviewId(Long postReviewId) {
        return list(new LambdaQueryWrapper<PostReviewCompletionSettlementReport>()
                .eq(PostReviewCompletionSettlementReport::getPostReviewId, postReviewId)
                .orderByAsc(PostReviewCompletionSettlementReport::getId));
    }
}
