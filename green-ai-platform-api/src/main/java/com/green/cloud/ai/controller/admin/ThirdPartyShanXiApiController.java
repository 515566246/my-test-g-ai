package com.green.cloud.ai.controller.admin;

import com.green.cloud.ai.api.dto.req.thrid.*;
import com.green.cloud.ai.third.ThirdPartyShanXiApiClient;
import com.green.cloud.framework.common.pojo.CommonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.annotation.security.PermitAll;
import javax.validation.Valid;


/**
 * @author: leigao
 * @Date: 2026/11/05
 * @Description:
 */
@Api(tags = "ThirdPartyApiController", value = "作为第三方接口")
@Slf4j
@RestController
@RequestMapping("/third")
public class ThirdPartyShanXiApiController {

    @Autowired
    private ThirdPartyShanXiApiClient thirdPartyApiClient;


    @ApiOperation(value = "三方登录，获取token")
    @GetMapping(value = "/login")
    @PermitAll
    public CommonResult<String> login() {
        return CommonResult.success(thirdPartyApiClient.login());
    }

    @ApiOperation(value = "获取最大编码测试")
    @GetMapping (value = "/getMaxCode")
    @PermitAll
    public CommonResult<String> getMaxCode() {
        return CommonResult.success(thirdPartyApiClient.getMaxCode());

    }

    @ApiOperation(value = "获取total测试one")
    @PostMapping(value = "/getPowerPictureList")
    @PermitAll
    public CommonResult<Void> getPowerPictureList(@RequestBody @Valid PowerPictureQueryDTO powerPictureQueryDTO) {
        thirdPartyApiClient.getPowerPictureList(powerPictureQueryDTO);
        return CommonResult.success();
    }

    @ApiOperation(value = "获取total测试two")
    @PostMapping(value = "/getPowerWorkFlowList")
    @PermitAll
    public CommonResult<Void> getPowerWorkFlowList(@RequestBody @Valid PowerWorkFlowQueryDTO powerWorkFlowQueryDTO) {
        thirdPartyApiClient.getPowerWorkFlowList(powerWorkFlowQueryDTO);
        return CommonResult.success();
    }


    @ApiOperation(value = "获取投资计划数据")
    @GetMapping(value = "/getPlan")
    @PermitAll
    public CommonResult<InvestmentPlanRespDTO> getInvestmentPlan(
            @RequestParam(value = "type", defaultValue = "2") Integer type,
            @RequestParam(value = "targetYear", defaultValue = "2026") String targetYear) {

        InvestmentPlanRespDTO result = thirdPartyApiClient.getInvestmentPlan(type, targetYear);

        return CommonResult.success(result);
    }


    @ApiOperation(value = "年度目标与进度统计")
    @GetMapping(value = "/getStageRate")
    @PermitAll
    public CommonResult<StageRateRespDTO> getStageRate(
            @RequestParam(value = "targetYear", required = false) String targetYear) {

        StageRateRespDTO result = thirdPartyApiClient.getStageRate(targetYear);

        return CommonResult.success(result);
    }


    @ApiOperation(value = "获取指标配置信息")
    @GetMapping(value = "/getConfigInfo")
    @PermitAll
    public CommonResult<BiConfigInfoRespDTO> getConfigInfo() {
        // 直接调用，无需入参
        BiConfigInfoRespDTO result = thirdPartyApiClient.getBiConfigInfo();
        return CommonResult.success(result);
    }


    @ApiOperation(value = "分页查询新闻文件")
    @PostMapping("/page")
    @PermitAll
    public CommonResult<PageRespDTO<NewsPolicyRecordDTO>> pageLawFiles(@RequestBody PageQueryDTO queryDTO) {
        // 如果前端不传，默认 current=1, size=10 由 DTO 默认值保证
        PageRespDTO<NewsPolicyRecordDTO> result = thirdPartyApiClient.pageNewsPolicies(queryDTO);
        return CommonResult.success(result);
    }


    @ApiOperation(value = "获取新闻政策文件详情")
    @GetMapping("/detail/{id}")
    @PermitAll
    public CommonResult<NewsPolicyRecordDTO> getNewsPolicyDetail(
            @PathVariable("id") String id) {

        NewsPolicyRecordDTO result = thirdPartyApiClient.getNewsPolicyDetail(id);

        return CommonResult.success(result);
    }



    @ApiOperation(value = "创建工作任务")
    @PostMapping("/create")
    @PermitAll
    public CommonResult<String> createTask(@RequestBody @Valid TaskCreateReqDTO reqDTO) {
        // 调用第三方接口创建任务，返回生成的 ID
        String newId = thirdPartyApiClient.createTask(reqDTO);

        return CommonResult.success(newId);
    }


    @ApiOperation(value = "更新工作任务")
    @PutMapping("/update")
    @PermitAll
    public CommonResult<Void> updateTask(@RequestBody TaskCreateReqDTO reqDTO) {
        thirdPartyApiClient.updateTask(reqDTO);
        return CommonResult.success(null); // 成功无数据返回
    }


    @ApiOperation(value = "个人代办数量")
    @GetMapping("/todo/count")
    @PermitAll
    public CommonResult<Integer> getTodoCount(@RequestBody @Valid TodoCountQueryDTO queryDTO) {
        PowerPictureQueryDTO powerPictureQueryDTO = new PowerPictureQueryDTO();
        powerPictureQueryDTO.setUserId(queryDTO.getUserId());

        PowerWorkFlowQueryDTO powerWorkFlowQueryDTO = new PowerWorkFlowQueryDTO();
        powerWorkFlowQueryDTO.setExcludeProcessDefinitionKey(queryDTO.getExcludeProcessDefinitionKey());

        Integer totalOne = thirdPartyApiClient.getPowerPictureList(powerPictureQueryDTO);
        Integer totalTwo = thirdPartyApiClient.getPowerWorkFlowList(powerWorkFlowQueryDTO);

        log.info("totalOne: {}, totalTwo: {}", totalOne, totalTwo);
        Integer count = totalOne + totalTwo;
        return CommonResult.success(count);
    }


}
