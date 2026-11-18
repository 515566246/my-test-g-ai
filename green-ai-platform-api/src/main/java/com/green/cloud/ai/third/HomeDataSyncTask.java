package com.green.cloud.ai.third;

import com.green.cloud.ai.api.dto.req.thrid.*;
import com.green.cloud.ai.infrastructure.constant.HomeDataTypeConstants;
import com.green.cloud.ai.service.HomeDataService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class HomeDataSyncTask {

    @Autowired
    private  HomeDataService homeDataService;
    @Autowired
    private  ThirdPartyShanXiApiClient thirdPartyApiClient;

    // 每天凌晨 2 点同步
    //@Scheduled(cron = "0 0 2 * * ?")
    public void syncAllData() {
        log.info("开始同步首页聚合数据...");
        try {
            // 1. 同步投资计划
            InvestmentPlanRespDTO investment = thirdPartyApiClient.getInvestmentPlan(2,"");
            homeDataService.syncData(HomeDataTypeConstants.INVESTMENT_PLAN, investment);

            // 2. 同步阶段完成率
            StageRateRespDTO stageRate = thirdPartyApiClient.getStageRate("");
            homeDataService.syncData(HomeDataTypeConstants.STAGE_RATE, stageRate);

            //3、同步指标信息
            BiConfigInfoRespDTO biConfig = thirdPartyApiClient.getBiConfigInfo();
            homeDataService.syncData(HomeDataTypeConstants.INDICATOR_INFO, biConfig);

            //4、同步新闻政策
            PageQueryDTO queryDTO = new PageQueryDTO();
            queryDTO.setCurrent(1);
            queryDTO.setSize(10);
            PageRespDTO<NewsPolicyRecordDTO> newsPolicy = thirdPartyApiClient.pageNewsPolicies(queryDTO);
            homeDataService.syncData(HomeDataTypeConstants.NEWS_POLICY, newsPolicy);

        } catch (Exception e) {
            log.error("同步首页聚合数据异常", e);
        }
        log.info("同步首页聚合数据结束");
    }
}