package com.green.cloud.ai.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.green.cloud.ai.entity.PostReviewCompletionSettlementReport;

import java.util.List;

/**
 * 后评价竣工结算总表 服务接口
 */
public interface PostReviewCompletionSettlementReportService extends IService<PostReviewCompletionSettlementReport> {

    /**
     * 查询某后评价下的全部竣工结算总表数据
     */
    List<PostReviewCompletionSettlementReport> listByPostReviewId(Long postReviewId);
}
