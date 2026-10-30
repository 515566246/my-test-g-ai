package com.green.cloud.ai.controller;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import com.green.cloud.ai.api.dto.req.AiProjectReviewStatusUpdateReqVO;
import com.green.cloud.ai.api.dto.req.ai.*;
import com.green.cloud.ai.api.dto.resp.ai.OverviewStatisticsRespVO;
import com.green.cloud.ai.api.dto.resp.ai.ProjectOverlapRespVO;
import com.green.cloud.ai.api.dto.resp.ai.ProvinceStatisticsRespVO;
import com.green.cloud.ai.api.dto.resp.report.SxRoadLineDataDTO;
import com.green.cloud.ai.domain.rpc.ReportSxResultApi;
import com.green.cloud.ai.entity.AiProject;
import com.green.cloud.ai.entity.ProjectRelation;
import com.green.cloud.ai.enums.ProjectRelationCreateTypeEnum;
import com.green.cloud.ai.enums.ProjectStageEnum;
import com.green.cloud.ai.infrastructure.RouteConstant;
import com.green.cloud.ai.service.AiProjectService;
import com.green.cloud.ai.service.ProjectRelationService;
import com.green.cloud.framework.common.pojo.CommonResult;
import com.green.cloud.framework.common.pojo.PageResult;
import com.green.cloud.product.wind.enums.project.ProjectStatusEnum;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.security.PermitAll;
import javax.validation.Valid;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 *  控制器
 */
@RestController
@RequestMapping(RouteConstant.API_PREFIX +"/api/aiProject")
@Api(tags = "项目管理")
@Slf4j
@RequiredArgsConstructor
public class AiProjectController {

    private final AiProjectService service;
    private final ProjectRelationService projectRelationService;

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
        return CommonResult.error(400, "项目编号已存在");
    }


    @ApiOperation("更新")
    @PutMapping("/update/{projectId}")
    @PermitAll
    public CommonResult<Boolean> update(@PathVariable("projectId") Long projectId, @RequestBody AiProjectUpdateByUserReqVO updateReqDTO) {
        AiProject aiProject = service.getAiProject(projectId);
        if (aiProject == null) {
            return CommonResult.error(400, "项目不存在");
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
    @PostMapping("/page")
    @PermitAll
    public CommonResult<PageResult<AiProjectRespDTO>> page(@RequestBody AiProjectPageReqVO pageReqDTO) {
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

    @ApiOperation("更新厂区范围、风机、升压站")
    @PutMapping("/updateCoordinate/{projectId}")
    @PermitAll
    public CommonResult<Boolean> updateCoordinate(@PathVariable("projectId") Long projectId, @RequestBody AiProjectUpdateByUserReqVO updateReqDTO) {
        AiProject aiProject = service.getAiProject(projectId);
        if (aiProject == null) {
            return CommonResult.error(400, "项目不存在");
        }
        // 1. 判断是否传入了需要监听的字段
        // 只要 coordinate, windTurbinePoints, boosterStationLocations 中任意一个不为空，则认为发生了编辑
        boolean hasCoordinateEdit = CollUtil.isNotEmpty(updateReqDTO.getCoordinate());
        boolean hasTurbineEdit = CollUtil.isNotEmpty(updateReqDTO.getWindTurbinePoints());
        boolean hasBoosterEdit = CollUtil.isNotEmpty(updateReqDTO.getBoosterStationLocations());

        if (hasCoordinateEdit || hasTurbineEdit || hasBoosterEdit) {
            // 2. 只更新我们允许修改的这三个字段（如果前端传了值）
            if (hasCoordinateEdit) {
                aiProject.setCoordinate(updateReqDTO.getCoordinate());
            }
            if (hasTurbineEdit) {
                aiProject.setWindTurbinePoints(updateReqDTO.getWindTurbinePoints());
            }
            if (hasBoosterEdit) {
                aiProject.setBoosterStationLocations(updateReqDTO.getBoosterStationLocations());
            }

            // 3. 标记为需要重跑  不在标记冲泡，需要单独调用接口触发修改该值
            aiProject.setIsReturnProject((byte) 0);

        } else {
            return CommonResult.error(400, "未检测到场区范围、风机点位或升压站位置的变更数据");
        }
        service.updateAiProject(aiProject);
        return CommonResult.success(true);
    }

    @ApiOperation("更新重跑项目状态 isReturnProject=1 重新计算  isReturnProject=0 不重新计算")
    @PutMapping("/updateCalculateStatus/{projectId}")
    @PermitAll
    public CommonResult<Boolean> updateCalculateStatus(@PathVariable("projectId") Long projectId,@RequestParam("isReturnProject")  Byte isReturnProject) {
        AiProject aiProject = service.getAiProject(projectId);
        if (aiProject == null) {
            return CommonResult.error(400, "项目不存在");
        }
        ProjectRelation relation = projectRelationService.getByAiProjectIdCreateType(projectId, ProjectRelationCreateTypeEnum.AI_CALCULATION.getCode());
        if(relation!=null){
            if (!relation.getReportProjectStatus().equals(ProjectStatusEnum.COMPLETED.getStatusCode())) {
                return CommonResult.error(400, "项目计算中，无法修改重新计算状态");
            }
        }
        aiProject.setIsReturnProject(isReturnProject);
        service.updateAiProject(aiProject);
        return CommonResult.success(true);
    }

    @ApiOperation("更新核查信息")
    @PutMapping("/update-verify-info")
    @PermitAll
    public CommonResult<Boolean> updateVerifyInfo(@RequestBody AiProjectVerifyUpdateReqVO updateReqVO) {
        service.updateVerifyInfo(updateReqVO);
        return CommonResult.success(true);
    }


    @ApiOperation("更新项目负责人")
    @PutMapping("/update-manager")
    @PermitAll
    public CommonResult<Boolean> updateManager(@RequestBody AiProjectManagerUpdateReqVO updateReqVO) {
        service.updateManagerInfo(updateReqVO);
        return CommonResult.success(true);
    }

    @ApiOperation("检测项目区域交叉")
    @PostMapping("/check-overlap/{projectId}")
    @PermitAll
    public CommonResult<ProjectOverlapRespVO> checkOverlap(@PathVariable("projectId") Long projectId) {
        if (projectId == null) {
            return CommonResult.error(400, "项目ID不能为空");
        }
        AiProject project = service.getAiProject(projectId);
        if (project == null) {
            return CommonResult.error(400, "项目不存在");
        }
        ProjectOverlapRespVO result = service.checkProjectOverlap(project);
        return CommonResult.success(result);
    }

    @ApiOperation("更新项目阶段")
    @PutMapping("/update-stage")
    @PermitAll
    public CommonResult<Boolean> updateProjectStage(@RequestBody AiProjectStageUpdateReqVO updateReqVO) {
        service.updateProjectStage(updateReqVO);
        return CommonResult.success(true);
    }

    @ApiOperation("5. 进入下一阶段")
    @PostMapping("/start-stage")
    @PermitAll
    public CommonResult<Boolean> startStage(@RequestBody AiProjectStageUpdateReqVO reqVO) {
        // 校验参数
        if (reqVO.getId() == null || reqVO.getNewStage() == null) {
            return CommonResult.error(400, "项目ID和当前阶段不能为空");
        }
        // 调用 Service 层进行校验和状态更新
        service.checkRequiredFilesAndProceed(reqVO);
        return CommonResult.success(true);
    }

    /**
     * 更新项目各阶段审查状态（公共接口）
     */
    @ApiOperation("更新项目各阶段审查状态接口")
    @PostMapping("/updateReviewStatus")
    @PermitAll
    public CommonResult<Boolean> updateReviewStatus(@Valid @RequestBody AiProjectReviewStatusUpdateReqVO reqVO) {
        service.updateReviewStatus(reqVO);
        return CommonResult.success(true);
    }



    private final ReportSxResultApi reportSxResultApi;

    @ApiOperation("获取项目道路线路数据")
    @GetMapping("/roadLine/{projectId}")
    @PermitAll
    public CommonResult<SxRoadLineDataDTO> getRoadAndLineData(@PathVariable("projectId") Long projectId) {
        AiProject aiProject = service.getAiProject(projectId);
        if (aiProject == null) {
            return CommonResult.error(400, "项目不存在");
        }
        ProjectRelation relation = projectRelationService.getByAiProjectIdCreateType(
                projectId, ProjectRelationCreateTypeEnum.AI_CALCULATION.getCode());
        if (relation == null || relation.getReportProjectId() == null) {
            return CommonResult.error(400, "未查询到智能选址的可研项目关联");
        }
        Integer status = relation.getReportProjectStatus();
        if (!ProjectStatusEnum.COMPLETED.getStatusCode().equals(status)) {
            return CommonResult.error(400, "可研项目尚未计算完成，无法获取道路线路数据，当前状态: " + status);
        }
        SxRoadLineDataDTO result = reportSxResultApi
                .getRoadAndLineData(relation.getReportProjectId())
                .getCheckedData();
        return CommonResult.success(result);
    }
}