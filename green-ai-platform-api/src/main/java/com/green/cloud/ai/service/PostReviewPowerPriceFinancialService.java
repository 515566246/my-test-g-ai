package com.green.cloud.ai.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.green.cloud.ai.entity.PostReviewPowerPriceFinancial;

import java.util.List;

/**
 * 后评价项目电量电价（财务报表） 服务接口
 */
public interface PostReviewPowerPriceFinancialService extends IService<PostReviewPowerPriceFinancial> {

    /**
     * 查询某后评价下的全部电量电价（财务报表）数据
     */
    List<PostReviewPowerPriceFinancial> listByPostReviewId(Long postReviewId);
}
