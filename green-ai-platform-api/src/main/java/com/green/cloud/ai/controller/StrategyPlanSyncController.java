package com.green.cloud.ai.controller;

import com.green.cloud.ai.api.dto.req.PolicyNewsPageReqVO;
import com.green.cloud.ai.api.dto.req.PolicyNewsSyncReqDTO;
import com.green.cloud.ai.api.dto.req.StrategyPlanPageReqVO;
import com.green.cloud.ai.api.dto.req.StrategyPlanSyncReqDTO;
import com.green.cloud.ai.api.dto.resp.PolicyNewsVO;
import com.green.cloud.ai.api.dto.resp.StrategyPlanStructureVO;
import com.green.cloud.ai.api.dto.resp.StrategyPlanTargetVO;
import com.green.cloud.ai.service.StrategyPlanSyncService;
import com.green.cloud.framework.common.pojo.CommonResult;
import com.green.cloud.framework.common.pojo.PageResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.annotation.security.PermitAll;
import javax.validation.Valid;
import java.util.List;

/**
 * 战略规划/政策新闻 数据同步与查询 控制器
 */
@RestController
@RequestMapping("/api/strategyPlan")
@Api(tags = "战略规划数据同步与查询")
@Slf4j
public class StrategyPlanSyncController {

    @Autowired
    private StrategyPlanSyncService strategyPlanSyncService;

    // ============ 同步接口（供外部系统推送） ============

    @ApiOperation("接收战略规划数据（增量upsert，覆盖为最新值）")
    @PostMapping("/sync/plan")
    @PermitAll
    public CommonResult<Integer> syncPlan(@RequestBody @Valid StrategyPlanSyncReqDTO reqDTO) {
        return CommonResult.success(strategyPlanSyncService.syncStrategyPlan(reqDTO));
    }

    @ApiOperation("接收政策新闻（增量upsert，按源系统+外部ID去重更新）")
    @PostMapping("/sync/news")
    @PermitAll
    public CommonResult<Integer> syncNews(@RequestBody @Valid PolicyNewsSyncReqDTO reqDTO) {
        return CommonResult.success(strategyPlanSyncService.syncPolicyNews(reqDTO));
    }

    // ============ 查询接口（供前端展示） ============

    @ApiOperation("查询最新战略规划指标（卡片整卡展示）")
    @GetMapping("/latestTargets")
    @PermitAll
    public CommonResult<List<StrategyPlanTargetVO>> latestTargets(
            @RequestParam(value = "planPeriod", required = false) String planPeriod,
            @RequestParam(value = "cityCode", required = false) String cityCode) {
        return CommonResult.success(strategyPlanSyncService.getLatestTargets(planPeriod, cityCode));
    }

    @ApiOperation("分页查询战略规划指标")
    @PostMapping("/target/page")
    @PermitAll
    public CommonResult<PageResult<StrategyPlanTargetVO>> targetPage(@RequestBody StrategyPlanPageReqVO pageReqVO) {
        return CommonResult.success(strategyPlanSyncService.getTargetPage(pageReqVO));
    }

    @ApiOperation("分页查询战略规划完成结构")
    @PostMapping("/structure/page")
    @PermitAll
    public CommonResult<PageResult<StrategyPlanStructureVO>> structurePage(@RequestBody StrategyPlanPageReqVO pageReqVO) {
        return CommonResult.success(strategyPlanSyncService.getStructurePage(pageReqVO));
    }

    @ApiOperation("分页查询政策新闻（列表页）")
    @PostMapping("/news/page")
    @PermitAll
    public CommonResult<PageResult<PolicyNewsVO>> newsPage(@RequestBody PolicyNewsPageReqVO pageReqVO) {
        return CommonResult.success(strategyPlanSyncService.getNewsPage(pageReqVO));
    }
}
