package com.green.cloud.ai.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.green.cloud.ai.entity.PostReviewMonthlyPowerGeneration;

import java.util.List;

/**
 * 后评价场区月发电量 服务接口
 */
public interface PostReviewMonthlyPowerGenerationService extends IService<PostReviewMonthlyPowerGeneration> {

    /**
     * 查询某后评价下的全部月发电量数据
     */
    List<PostReviewMonthlyPowerGeneration> listByPostReviewId(Long postReviewId);
}
