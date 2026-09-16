package com.green.cloud.ai.controller;

import com.green.cloud.ai.api.dto.req.ReviewRelationAddReqDTO;
import com.green.cloud.ai.api.dto.req.ReviewRelationPageReqVO;
import com.green.cloud.ai.api.dto.resp.ProjectRelationRespDTO;
import com.green.cloud.ai.api.dto.resp.ReviewRelationVO;
import com.green.cloud.ai.service.ReviewRelationService;
import com.green.cloud.framework.common.pojo.CommonResult;
import com.green.cloud.framework.common.pojo.PageResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.annotation.security.PermitAll;
import javax.validation.Valid;

/**
 * 智能评审报告关联表 控制器
 */
@RestController
@RequestMapping("/api/reviewRelation")
@Api(tags = "智能评审报告关联管理")
@Slf4j
@RequiredArgsConstructor
public class ReviewRelationController {

    @Autowired
    private ReviewRelationService reviewRelationService;

    @ApiOperation("创建智能评审报告关联")
    @PostMapping("/create")
    @PermitAll
    public CommonResult<Void> create(@RequestBody @Valid ReviewRelationAddReqDTO addReqDTO) {
        reviewRelationService.saveAndUpateReviewRelation(addReqDTO);
        return CommonResult.success();
    }


    @ApiOperation("删除智能评审报告关联")
    @PostMapping("/delete/{reviewProjectId}")
    @PermitAll
    public CommonResult<Boolean> delete(@PathVariable("reviewProjectId") Long reviewProjectId) {
        return CommonResult.success(reviewRelationService.deleteByReviewProjectId(reviewProjectId));
    }

    @ApiOperation("分页查询智能评审报告")
    @PostMapping("/page")
    @PermitAll
    public CommonResult<PageResult<ReviewRelationVO>> page(@RequestBody ReviewRelationPageReqVO pageReqVO) {
        return CommonResult.success(reviewRelationService.getReviewRelationPage(pageReqVO));
    }


    @ApiOperation("根据智能评审ID获取智能评审报告关联详情")
    @GetMapping("/get/{reviewProjectId}")
    @PermitAll
    public CommonResult<ProjectRelationRespDTO> get(@PathVariable("reviewProjectId") Long reviewProjectId) {
        return CommonResult.success(reviewRelationService.getReviewRelationByReviewId(reviewProjectId));
    }
}