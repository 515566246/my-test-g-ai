package com.green.cloud.ai.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.green.cloud.ai.entity.PostReviewPowerPrice;

import java.util.List;

/**
 * 后评价项目电量电价 服务接口
 */
public interface PostReviewPowerPriceService extends IService<PostReviewPowerPrice> {

    /**
     * 查询某后评价下的全部电量电价数据
     */
    List<PostReviewPowerPrice> listByPostReviewId(Long postReviewId);
}
