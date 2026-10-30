package com.green.cloud.ai.controller;

import com.green.cloud.ai.api.dto.req.ai.ApiInvokeLogPageReqVO;
import com.green.cloud.ai.api.dto.req.ai.ApiInvokeLogRespDTO;
import com.green.cloud.ai.entity.ApiInvokeLog;
import com.green.cloud.ai.infrastructure.RouteConstant;
import com.green.cloud.ai.service.ApiInvokeLogService;
import com.green.cloud.framework.common.pojo.CommonResult;
import com.green.cloud.framework.common.pojo.PageResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.security.PermitAll;

/**
 * 通用接口调用与回调日志表(合并版) 控制器
 */
@RestController
@RequestMapping(RouteConstant.API_PREFIX +"/api/apiInvokeLog")
@Api(tags = "通用接口调用与回调日志表(合并版)")
@Slf4j
@RequiredArgsConstructor
public class ApiInvokeLogController {

        private final ApiInvokeLogService service;

        @ApiOperation("创建通用接口调用与回调日志表(合并版)")
        @PostMapping("/create")
        @PermitAll
        public CommonResult<Long> create(@RequestBody ApiInvokeLog createReqDTO) {
            Long id = service.createApiInvokeLog(createReqDTO);
            return CommonResult.success(id);
        }

        @ApiOperation("更新通用接口调用与回调日志表(合并版)")
        @PutMapping("/update")
        @PermitAll
        public CommonResult<Boolean> update(@RequestBody ApiInvokeLog updateReqDTO) {
            service.updateApiInvokeLog(updateReqDTO);
            return CommonResult.success(true);
        }

        @ApiOperation("删除通用接口调用与回调日志表(合并版)")
        @DeleteMapping("/delete")
        public CommonResult<Boolean> delete(@RequestParam("id") Long id) {
            service.deleteApiInvokeLog(id);
            return CommonResult.success(true);
        }

        @ApiOperation("获取通用接口调用与回调日志表(合并版)详情")
        @GetMapping("/get")
        @PermitAll
        public CommonResult<ApiInvokeLog> get(@RequestParam("id") Long id) {
                ApiInvokeLog respDTO = service.getApiInvokeLog(id);
            return CommonResult.success(respDTO);
        }

        @ApiOperation("分页查询通用接口调用与回调日志表(合并版)")
        @GetMapping("/page")
        @PermitAll
        public CommonResult<PageResult<ApiInvokeLogRespDTO>> page(ApiInvokeLogPageReqVO pageReqDTO) {
            PageResult<ApiInvokeLogRespDTO> pageResult = service.getApiInvokeLogPage(pageReqDTO);
            return CommonResult.success(pageResult);
        }
}