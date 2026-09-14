package com.green.cloud.ai.controller;

import com.green.cloud.ai.api.dto.resp.HomePageVO;
import com.green.cloud.ai.service.HomePageService;
import com.green.cloud.framework.common.pojo.CommonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.security.PermitAll;

/**
 * 首页看板 控制器
 */
@RestController
@RequestMapping("/api/homepage")
@Api(tags = "首页看板")
@Slf4j
public class HomePageController {

    @Autowired
    private HomePageService homePageService;

    @ApiOperation("获取首页看板聚合数据")
    @GetMapping
    @PermitAll
    public CommonResult<HomePageVO> getHomePage(
            @RequestParam(value = "cityCode", required = false) String cityCode,
            @RequestParam(value = "targetYear", required = false) Integer targetYear,
            @RequestParam(value = "newsSize", required = false) Integer newsSize) {
        return CommonResult.success(homePageService.getHomePage(cityCode, targetYear, newsSize));
    }
}
