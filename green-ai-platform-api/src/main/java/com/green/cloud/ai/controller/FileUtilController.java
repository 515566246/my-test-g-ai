package com.green.cloud.ai.controller;

import com.green.cloud.ai.infrastructure.RouteConstant;
import com.green.cloud.framework.common.pojo.CommonResult;
import com.green.cloud.obs.FileManageApi;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.annotation.security.PermitAll;

/**
 *  控制器
 */
@RestController
@RequestMapping(RouteConstant.API_PREFIX +"/api/file/")
@Api(tags = "文件路完整路径获取")
@Slf4j
@RequiredArgsConstructor
public class FileUtilController {

    @Resource
    private FileManageApi fileManageApi;

    @ApiOperation("获取临时完整路径")
    @GetMapping("/getObjectKeyTempUrl")
    @PermitAll
    public CommonResult<String> create(String path) {
        return fileManageApi.getObjectKeyTempUrl(path);
    }
    @ApiOperation("获取完整路径")
    @GetMapping("/getObjectKeyUrl")
    @PermitAll
    public CommonResult<String> getObjectKeyUrl(String path) {
        String result = fileManageApi.getObjectKeyUrl(path);
        return CommonResult.success(result);
    }
}