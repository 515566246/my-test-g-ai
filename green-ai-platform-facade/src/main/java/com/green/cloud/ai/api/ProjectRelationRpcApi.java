package com.green.cloud.ai.api;

import com.green.cloud.ai.ApiConstants;
import com.green.cloud.ai.api.dto.resp.ProjectRelationRespDTO;
import com.green.cloud.framework.common.pojo.CommonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 项目关联关系 RPC 接口
 * 注意:若 ApiConstants 中无 NAME 常量,请将 @FeignClient 的 name 对齐现有 ProjectRpcApi 的写法
 */
@FeignClient(name = ApiConstants.NAME)
public interface ProjectRelationRpcApi {

    String PREFIX = ApiConstants.PREFIX + "/ai/project-relation";

    @GetMapping(PREFIX + "/get-by-report-project-id")
    CommonResult<ProjectRelationRespDTO> getByReportProjectId(@RequestParam("reportProjectId") Long reportProjectId);
}
