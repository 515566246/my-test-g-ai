package com.green.cloud.ai.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.green.cloud.ai.entity.PostReviewLoanInfo;
import com.green.cloud.ai.mapper.PostReviewLoanInfoMapper;
import com.green.cloud.ai.service.PostReviewLoanInfoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 后评价贷款合同明细 服务实现类
 */
@Slf4j
@Service
public class PostReviewLoanInfoServiceImpl extends ServiceImpl<PostReviewLoanInfoMapper, PostReviewLoanInfo>
        implements PostReviewLoanInfoService {

    @Override
    public List<PostReviewLoanInfo> listByPostReviewId(Long postReviewId) {
        return list(new LambdaQueryWrapper<PostReviewLoanInfo>()
                .eq(PostReviewLoanInfo::getPostReviewId, postReviewId)
                .orderByAsc(PostReviewLoanInfo::getId));
    }
}
