package com.green.cloud.ai.controller.admin;

import com.green.cloud.ai.service.HomeDataService;
import com.green.cloud.framework.common.pojo.CommonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.security.PermitAll;
import java.util.Map;

@Api(tags = "首页数据聚合接口")
@RestController
@RequestMapping("/api/home")
@RequiredArgsConstructor
public class HomeDataController {

    @Autowired
    private HomeDataService homeDataService;

    @ApiOperation(value = "获取首页所有聚合数据")
    @GetMapping("/getAll")
    @PermitAll
    public CommonResult<Map<String, Object>> getAllData() {
        Map<String, Object> result = homeDataService.getAllDataGrouped();
        return CommonResult.success(result);
    }
}