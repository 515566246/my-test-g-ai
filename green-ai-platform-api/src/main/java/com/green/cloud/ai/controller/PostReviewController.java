package com.green.cloud.ai.controller;

import com.green.cloud.ai.api.dto.req.PostReviewPageReqVO;
import com.green.cloud.ai.controller.dto.PostReviewSaveOrUpDateDTO;
import com.green.cloud.ai.entity.PostReview;
import com.green.cloud.ai.entity.PostReviewFile;
import com.green.cloud.ai.infrastructure.RouteConstant;
import com.green.cloud.ai.service.PostReviewFileService;
import com.green.cloud.ai.service.PostReviewService;
import com.green.cloud.framework.common.pojo.CommonResult;
import com.green.cloud.framework.common.pojo.PageResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * 后评价管理 控制器
 */
@RestController
@RequestMapping(RouteConstant.API_PREFIX + "/api/post_review")
@Api(tags = "后评价管理")
@Slf4j
public class PostReviewController {

    @Resource
    private PostReviewService postReviewService;

    @Resource
    private PostReviewFileService postReviewFileService;

    @ApiOperation("新增后评价")
    @PostMapping("/create")
    public CommonResult<Long> create(@RequestBody PostReviewSaveOrUpDateDTO postReviewSaveOrUpDateDTO) {
        return CommonResult.success(postReviewService.createPostReview(postReviewSaveOrUpDateDTO));
    }

    @ApiOperation("更新后评价")
    @PostMapping("/update")
    public CommonResult<Boolean> update(@RequestBody PostReviewSaveOrUpDateDTO entity) {
        postReviewService.updatePostReview(entity);
        return CommonResult.success(true);
    }

    @ApiOperation("开始计算")
    @PostMapping("/startCal/{id}")
    public CommonResult<Boolean> startCal(@PathVariable("id") Long id) {
        postReviewService.startCalPostReview(id);
        return CommonResult.success(true);
    }

    @ApiOperation("删除后评价(逻辑删除)")
    @PostMapping("/delete/{id}")
    public CommonResult<Boolean> delete(@PathVariable("id") Long id) {
        postReviewService.deletePostReview(id);
        return CommonResult.success(true);
    }

    @ApiOperation("根据ID查询后评价详情")
    @GetMapping("/get/{id}")
    public CommonResult<PostReview> get(@PathVariable("id") Long id) {
        return CommonResult.success(postReviewService.getPostReview(id));
    }

    @ApiOperation("分页查询后评价")
    @PostMapping("/page")
    public CommonResult<PageResult<PostReview>> page(@RequestBody PostReviewPageReqVO pageReqVO) {
        return CommonResult.success(postReviewService.getPostReviewPage(pageReqVO));
    }

    @ApiOperation("按后评价ID和文件类型查询已入库的解析数据")
    @GetMapping("/fileData")
    public CommonResult<List<Object>> fileData(@RequestParam("postReviewId") Long postReviewId,
                                               @RequestParam("fileType") Integer fileType) {
        return CommonResult.success(postReviewService.listFileDataByType(postReviewId, fileType));
    }

    @ApiOperation("根据后评价ID查询对应资料文件列表")
    @GetMapping("/file/list/{postReviewId}")
    public CommonResult<List<PostReviewFile>> listFiles(@PathVariable("postReviewId") Long postReviewId) {
        return CommonResult.success(postReviewFileService.listByPostReviewId(postReviewId));
    }
}
