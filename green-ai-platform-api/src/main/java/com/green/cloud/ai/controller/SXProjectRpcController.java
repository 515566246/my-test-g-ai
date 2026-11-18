package com.green.cloud.ai.controller;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.green.cloud.ai.api.ProjectRelationRpcApi;
import com.green.cloud.ai.api.ProjectRpcApi;
import com.green.cloud.ai.api.dto.resp.ProjectRelationRespDTO;
import com.green.cloud.ai.entity.AiProject;
import com.green.cloud.ai.entity.AiProjectReport;
import com.green.cloud.ai.entity.ProjectRelation;
import com.green.cloud.ai.entity.ReportProjectPO;
import com.green.cloud.ai.enums.ProjectRelationCreateTypeEnum;
import com.green.cloud.ai.enums.report.ReportParseStatusEnum;
import com.green.cloud.ai.enums.report.ReportSourceTypeEnum;
import com.green.cloud.ai.enums.report.ReportStatusEnum;
import com.green.cloud.ai.enums.report.ReportTypeEnum;
import com.green.cloud.ai.mapper.AiProjectReportMapper;
import com.green.cloud.ai.service.AiProjectService;
import com.green.cloud.ai.service.ProjectRelationService;
import com.green.cloud.ai.service.ReportProjectService;
import com.green.cloud.framework.common.exception.ServiceException;
import com.green.cloud.framework.common.pojo.CommonResult;
import com.green.cloud.product.wind.enums.project.ProjectTypeEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * 项目关联关系 RPC 实现（路径已在 SecurityConfiguration 中随 ApiConstants.PREFIX 放行）
 */
@Slf4j
@RestController
public class SXProjectRpcController implements ProjectRpcApi {

    @Resource
    private AiProjectService aiProjectService;


    @Override
    public CommonResult<Boolean> checkSxProjectById(Long id) {
        AiProject byId = aiProjectService.getById(id);
        if (byId == null) {
            return CommonResult.success(false);
        }
        return CommonResult.success(true);
    }
}
