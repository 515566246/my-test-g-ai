package com.green.cloud.ai.service;

import com.green.cloud.ai.api.dto.req.PolicyNewsPageReqVO;
import com.green.cloud.ai.api.dto.req.PolicyNewsSyncReqDTO;
import com.green.cloud.ai.api.dto.req.StrategyPlanPageReqVO;
import com.green.cloud.ai.api.dto.req.StrategyPlanSyncReqDTO;
import com.green.cloud.ai.api.dto.resp.PolicyNewsVO;
import com.green.cloud.ai.api.dto.resp.StrategyPlanStructureVO;
import com.green.cloud.ai.api.dto.resp.StrategyPlanTargetVO;
import com.green.cloud.framework.common.pojo.PageResult;

import java.util.List;

/**
 * 战略规划/政策新闻 数据同步与查询服务
 */
public interface StrategyPlanSyncService {

    /**
     * 接收战略规划数据（增量 upsert，直接覆盖为最新值）
     *
     * @param reqDTO 同步请求
     * @return 写入/更新条数
     */
    Integer syncStrategyPlan(StrategyPlanSyncReqDTO reqDTO);

    /**
     * 接收政策新闻（增量 upsert，按 sourceSystem + externalId 去重更新）
     *
     * @param reqDTO 同步请求
     * @return 写入/更新条数
     */
    Integer syncPolicyNews(PolicyNewsSyncReqDTO reqDTO);

    /**
     * 查询最新战略规划数据（卡片整卡展示：指标 + 完成结构）
     *
     * @param planPeriod 规划期，为空取最新一条记录的规划期
     * @param cityCode   区划代码，为空默认 '0'
     * @return 指标列表
     */
    List<StrategyPlanTargetVO> getLatestTargets(String planPeriod, String cityCode);

    /**
     * 分页查询战略规划指标
     */
    PageResult<StrategyPlanTargetVO> getTargetPage(StrategyPlanPageReqVO pageReqVO);

    /**
     * 分页查询战略规划完成结构
     */
    PageResult<StrategyPlanStructureVO> getStructurePage(StrategyPlanPageReqVO pageReqVO);

    /**
     * 分页查询政策新闻（列表页）
     */
    PageResult<PolicyNewsVO> getNewsPage(PolicyNewsPageReqVO pageReqVO);
}
