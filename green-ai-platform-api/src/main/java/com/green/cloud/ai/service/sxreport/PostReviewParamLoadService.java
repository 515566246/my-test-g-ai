package com.green.cloud.ai.service.sxreport;


import com.green.cloud.ai.controller.dto.PostReviewParamContext;
import com.green.cloud.ai.controller.dto.PostReviewParamReq;

/**
 * 后评价参数上下文加载服务。
 * <p>第一阶段：根据入参把后续参数计算所需的全部数据一次性加载到 {@link PostReviewParamContext}。
 * <p>第二阶段各参数独立计算方法以该上下文为入参。
 */
public interface PostReviewParamLoadService {

    /**
     * 加载参数上下文。
     *
     * @param req 入参（aiReportId / aiProjectId / postReviewId / reportProjectId 至少一个）
     * @return 上下文（所有数据已加载完毕，含完整年区间）
     */
    PostReviewParamContext loadContext(PostReviewParamReq req);
}