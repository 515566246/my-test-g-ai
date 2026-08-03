package com.green.cloud.ai.controller;

import com.green.cloud.ai.api.dto.req.ai.ConfigDataDto;
import com.green.cloud.ai.api.dto.req.configdata.BatchAddConfigDataReqDTO;
import com.green.cloud.ai.api.dto.req.configdata.BatchAddResult;
import com.green.cloud.ai.api.dto.resp.ai.ConfigDataPageReqVO;
import com.green.cloud.ai.api.dto.resp.ai.ConfigDataRespDTO;
import com.green.cloud.ai.entity.ConfigData;
import com.green.cloud.ai.service.ConfigDataService;
import com.green.cloud.framework.common.pojo.CommonResult;
import com.green.cloud.framework.common.pojo.PageResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.security.PermitAll;
import java.util.List;

/**
 * 通用配置表 控制器
 */
@RestController
@RequestMapping("/api/configData")
@Api(tags = "通用配置表")
@Slf4j
@RequiredArgsConstructor
public class ConfigDataController {

    private final ConfigDataService service;


    @ApiOperation("1获取适用阶段列表")
    @GetMapping("/listStage")
    @PermitAll
    public CommonResult<List<ConfigData>> listStage() {
        ConfigDataDto configData = new ConfigDataDto();
        configData.setBizScenarioType("stage");
        List<ConfigData> respDTO = service.listConfigData(configData);
        return CommonResult.success(respDTO);
    }

    @ApiOperation("2根据parentId获取数据")
    @GetMapping("/listByParentId/{parentId}")
    @PermitAll
    public CommonResult<List<ConfigData>> listByParentId(@PathVariable("parentId") Long parentId) {
        ConfigDataDto configData = new ConfigDataDto();
        configData.setParentId(parentId);
        List<ConfigData> respDTO = service.listConfigData(configData);
        return CommonResult.success(respDTO);
    }

    @ApiOperation("3批量添加文件分类 (适用阶段下添加类型)")
    @PostMapping("/batchCreate")
    @PermitAll
    public CommonResult<BatchAddResult> batchCreate(@RequestBody BatchAddConfigDataReqDTO reqDTO) {
        BatchAddResult result = service.batchCreateConfigData(reqDTO);
        return CommonResult.success(result);
    }

    @ApiOperation("创建通用配置表")
    @PostMapping("/create")
    @PermitAll
    public CommonResult<Long> create(@RequestBody ConfigData createReqDTO) {
        Long id = service.createConfigData(createReqDTO);
        return CommonResult.success(id);
    }

    @ApiOperation("更新通用配置表")
    @PutMapping("/update")
    @PermitAll
    public CommonResult<Boolean> update(@RequestBody ConfigData updateReqDTO) {
        service.updateConfigData(updateReqDTO);
        return CommonResult.success(true);
    }

    @ApiOperation("删除通用配置表")
    @DeleteMapping("/delete")
    public CommonResult<Boolean> delete(@RequestParam("id") Long id) {
        service.deleteConfigData(id);
        return CommonResult.success(true);
    }

    @ApiOperation("获取通用配置表详情")
    @GetMapping("/get")
    @PermitAll
    public CommonResult<ConfigData> get(@RequestParam("id") Long id) {
        ConfigData respDTO = service.getConfigData(id);
        return CommonResult.success(respDTO);
    }

    @ApiOperation("分页查询通用配置表")
    @GetMapping("/page")
    @PermitAll
    public CommonResult<PageResult<ConfigDataRespDTO>> page(ConfigDataPageReqVO pageReqDTO) {
        PageResult<ConfigDataRespDTO> pageResult = service.getConfigDataPage(pageReqDTO);
        return CommonResult.success(pageResult);
    }

    @ApiOperation("获取通用配置列表")
    @GetMapping("/listConfigData")
    @PermitAll
    public CommonResult<List<ConfigData>> listConfigData(ConfigDataDto configData) {
        List<ConfigData> respDTO = service.listConfigData(configData);
        return CommonResult.success(respDTO);
    }


}