package com.green.cloud.ai.service;

import com.green.cloud.ai.api.dto.resp.HomePageVO;

/**
 * 首页聚合服务接口
 */
public interface HomePageService {

    /**
     * 获取首页看板聚合数据
     *
     * @param cityCode   行政区划代码（为空查全部；传则统计该区划及其下级）
     * @param targetYear 年度（为空取当前年份）
     * @param newsSize   政策新闻条数（为空默认5）
     * @return 首页聚合VO
     */
    HomePageVO getHomePage(String cityCode, Integer targetYear, Integer newsSize);
}
