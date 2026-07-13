package com.green.cloud.ai.controller;

import com.green.cloud.ai.api.dto.resp.ai.SiteSelectionConfigPageReqVO;
import com.green.cloud.ai.api.dto.resp.ai.SiteSelectionConfigRespDTO;
import com.green.cloud.ai.entity.SiteSelectionConfig;
import com.green.cloud.ai.service.SiteSelectionConfigService;
import com.green.cloud.framework.common.pojo.CommonResult;
import com.green.cloud.framework.common.pojo.PageResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.security.PermitAll;

/**
 *  控制器
 */
@RestController
@RequestMapping("/api/siteSelectionConfig")
@Api(tags = "选址配置")
@Slf4j
@RequiredArgsConstructor
public class SiteSelectionConfigController {

        private final SiteSelectionConfigService service;

        @ApiOperation("创建")
        @PostMapping("/create")
        @PermitAll
        public CommonResult<Long> create(@RequestBody SiteSelectionConfig createReqDTO) {
            Long id = service.createSiteSelectionConfig(createReqDTO);
            return CommonResult.success(id);
        }

        @ApiOperation("更新")
        @PutMapping("/update")
        @PermitAll
        public CommonResult<Boolean> update(@RequestBody SiteSelectionConfig updateReqDTO) {
            service.updateSiteSelectionConfig(updateReqDTO);
            return CommonResult.success(true);
        }

        @ApiOperation("删除")
        @DeleteMapping("/delete")
        public CommonResult<Boolean> delete(@RequestParam("id") Long id) {
            service.deleteSiteSelectionConfig(id);
            return CommonResult.success(true);
        }

        @ApiOperation("获取详情")
        @GetMapping("/get")
        @PermitAll
        public CommonResult<SiteSelectionConfig> get(@RequestParam("id") Long id) {
                SiteSelectionConfig respDTO = service.getSiteSelectionConfig(id);
            return CommonResult.success(respDTO);
        }

        @ApiOperation("获取最新配置")
        @GetMapping("/getLastConfig")
        @PermitAll
        public CommonResult<SiteSelectionConfig> getLastConfig() {
            return CommonResult.success(service.getLastSiteSelectionConfig());
        }

        @ApiOperation("分页查询")
        @GetMapping("/page")
        @PermitAll
        public CommonResult<PageResult<SiteSelectionConfigRespDTO>> page(SiteSelectionConfigPageReqVO pageReqDTO) {
            PageResult<SiteSelectionConfigRespDTO> pageResult = service.getSiteSelectionConfigPage(pageReqDTO);
            return CommonResult.success(pageResult);
        }
}