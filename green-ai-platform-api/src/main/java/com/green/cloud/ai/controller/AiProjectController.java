package com.green.cloud.ai.controller;

import cn.hutool.core.bean.BeanUtil;
import com.green.cloud.ai.api.dto.req.ai.*;
import com.green.cloud.ai.api.dto.resp.ai.OverviewStatisticsRespVO;
import com.green.cloud.ai.api.dto.resp.ai.ProvinceStatisticsRespVO;
import com.green.cloud.ai.entity.AiProject;
import com.green.cloud.ai.enums.ProjectStageEnum;
import com.green.cloud.ai.service.AiProjectService;
import com.green.cloud.framework.common.pojo.CommonResult;
import com.green.cloud.framework.common.pojo.PageResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.security.PermitAll;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 *  控制器
 */
@RestController
@RequestMapping("/api/aiProject")
@Api(tags = "项目管理")
@Slf4j
@RequiredArgsConstructor
public class AiProjectController {

        private final AiProjectService service;

        @ApiOperation("创建")
        @PostMapping("/create")
        @PermitAll
        public CommonResult<Long> create(@RequestBody AiProjectCreateByUserReqVO createReqDTO) {
            Long id = service.createByUser(createReqDTO);
            return CommonResult.success(id);
        }

        @ApiOperation("code查重")
        @PostMapping("/getAiProjectByCode")
        @PermitAll
        public CommonResult<Long> getAiProjectByCode(String code) {
            AiProject aiProjectByCode = service.getAiProjectByCode(code);
            Long id = aiProjectByCode.getId();
            if (id == null) {
                return CommonResult.success(null);
            }
            return CommonResult.error(400,"项目编号已存在");
        }

        @ApiOperation("更新")
        @PutMapping("/update/{projectId}")
        @PermitAll
        public CommonResult<Boolean> update(@PathVariable("projectId") Long projectId,@RequestBody AiProjectUpdateByUserReqVO updateReqDTO) {
            AiProject aiProject = service.getAiProject(projectId);
            if (aiProject == null) {
                return CommonResult.error(400,"项目不存在");
            }
            BeanUtil.copyProperties(updateReqDTO, aiProject, true);
            service.updateAiProject(aiProject);
            return CommonResult.success(true);
        }

        @ApiOperation("删除")
        @DeleteMapping("/delete")
        public CommonResult<Boolean> delete(@RequestParam("id") Long id) {
            service.deleteAiProject(id);
            return CommonResult.success(true);
        }

        @ApiOperation("获取详情")
        @GetMapping("/get")
        @PermitAll
        public CommonResult<AiProject> get(@RequestParam("id") Long id) {
                AiProject respDTO = service.getAiProject(id);
            return CommonResult.success(respDTO);
        }

        @ApiOperation("分页查询")
        @GetMapping("/page")
        @PermitAll
        public CommonResult<PageResult<AiProjectRespDTO>> page(AiProjectPageReqVO pageReqDTO) {
            PageResult<AiProjectRespDTO> pageResult = service.getAiProjectPage(pageReqDTO);
            return CommonResult.success(pageResult);
        }

    @ApiOperation("获取项目阶段枚举列表")
    @GetMapping("/stage-list")
    @PermitAll
    public CommonResult<List<Map<String, Object>>> getStageList() {
        List<Map<String, Object>> list = Arrays.stream(ProjectStageEnum.values())
                .map(e -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("code", e.getCode());
                    map.put("desc", e.getDesc());
                    return map;
                })
                .collect(Collectors.toList());
        return CommonResult.success(list);
    }

    @ApiOperation("统计接口1：省-市容量下钻统计")
    @PostMapping("/statistics/province-view")
    @PermitAll
    public CommonResult<List<ProvinceStatisticsRespVO>> getProvinceStatistics(@RequestBody ProvinceStatisticsReqVO reqVO) {
        return CommonResult.success(service.getProvinceStatistics(reqVO));
    }

    @ApiOperation("统计接口2：多维概览统计 (区域+阶段+项目类型)")
    @PostMapping("/statistics/overview")
    @PermitAll
    public CommonResult<OverviewStatisticsRespVO> getOverviewStatistics(@RequestBody OverviewStatisticsReqVO reqVO) {
        return CommonResult.success(service.getOverviewStatistics(reqVO));
    }
}