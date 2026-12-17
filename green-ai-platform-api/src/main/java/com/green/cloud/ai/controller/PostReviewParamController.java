package com.green.cloud.ai.controller;

import com.green.cloud.ai.api.dto.req.report.PostReviewParamCalcReq;
import com.green.cloud.ai.api.dto.req.report.PostReviewParamItem;
import com.green.cloud.ai.controller.dto.PostReviewParamContext;
import com.green.cloud.ai.controller.dto.PostReviewParamReq;
import com.green.cloud.ai.service.sxreport.PostReviewParamLoadService;
import com.green.cloud.ai.service.sxreport.PostReviewParamService;
import com.green.cloud.framework.common.pojo.CommonResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

import static com.green.cloud.framework.common.pojo.CommonResult.success;

/**
 * 后评价参数上下文 Controller。
 * <p>第一阶段只暴露 load-context，用于联调；第二阶段追加参数计算方法。
 */
@Tag(name = "管理后台 - 后评价参数")
@RestController
@RequestMapping("/ai/post-report/param")
public class PostReviewParamController {

    @Resource
    private PostReviewParamLoadService postReviewParamLoadService;

    @Resource
    private PostReviewParamService postReviewParamService;

    @PostMapping("/load-context")
    @Operation(summary = "加载参数上下文（第一阶段准备数据）",
            description = "入参至少传 aiReportId / aiProjectId / postReviewId / reportProjectId 之一；"
                    + "返回含可研参数、后评价各表数据、机型库、支持性文件、完整年区间的上下文对象")
    public CommonResult<PostReviewParamContext> loadContext(@RequestBody PostReviewParamReq req) {
        return success(postReviewParamLoadService.loadContext(req));
    }

    @PostMapping("/calc/all")
    @Operation(summary = "计算全部参数（第二阶段）",
            description = "内部先加载参数上下文，再计算所有参数；月发电量参数按入参 startMonth/endMonth 过滤")
    public CommonResult<List<PostReviewParamItem>> calcAll(@RequestBody PostReviewParamCalcReq req) {
        return success(postReviewParamService.calcAll(req));
    }
}