package com.green.cloud.ai.controller;

import com.green.cloud.ai.api.dto.req.ai.AiProjectFilePageReqVO;
import com.green.cloud.ai.api.dto.resp.ai.AiProjectFileRespDTO;
import com.green.cloud.ai.entity.AiProjectFile;
import com.green.cloud.ai.service.AiProjectFileService;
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
@RequestMapping("/api/aiProjectFile")
@Api(tags = "")
@Slf4j
@RequiredArgsConstructor
public class AiProjectFileController {

        private final AiProjectFileService service;

        @ApiOperation("创建")
        @PostMapping("/create")
        @PermitAll
        public CommonResult<Long> create(@RequestBody AiProjectFile createReqDTO) {
            Long id = service.createAiProjectFile(createReqDTO);
            return CommonResult.success(id);
        }

        @ApiOperation("更新")
        @PutMapping("/update")
        @PermitAll
        public CommonResult<Boolean> update(@RequestBody AiProjectFile updateReqDTO) {
            service.updateAiProjectFile(updateReqDTO);
            return CommonResult.success(true);
        }

        @ApiOperation("删除")
        @DeleteMapping("/delete")
        public CommonResult<Boolean> delete(@RequestParam("id") Long id) {
            service.deleteAiProjectFile(id);
            return CommonResult.success(true);
        }

        @ApiOperation("获取详情")
        @GetMapping("/get")
        @PermitAll
        public CommonResult<AiProjectFile> get(@RequestParam("id") Long id) {
                AiProjectFile respDTO = service.getAiProjectFile(id);
            return CommonResult.success(respDTO);
        }

        @ApiOperation("分页查询")
        @GetMapping("/page")
        @PermitAll
        public CommonResult<PageResult<AiProjectFileRespDTO>> page(AiProjectFilePageReqVO pageReqDTO) {
            PageResult<AiProjectFileRespDTO> pageResult = service.getAiProjectFilePage(pageReqDTO);
            return CommonResult.success(pageResult);
        }
}