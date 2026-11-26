package com.green.cloud.ai.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.green.cloud.ai.entity.PostReviewMainOperationData;

import java.util.List;

/**
 * 后评价项目主要经营数据 服务接口
 */
public interface PostReviewMainOperationDataService extends IService<PostReviewMainOperationData> {

    /**
     * 查询某后评价下的全部主要经营数据
     */
    List<PostReviewMainOperationData> listByPostReviewId(Long postReviewId);
}
