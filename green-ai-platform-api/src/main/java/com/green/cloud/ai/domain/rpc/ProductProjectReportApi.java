package com.green.cloud.ai.domain.rpc;

import com.green.cloud.framework.common.pojo.CommonResult;
import com.green.cloud.product.wind.api.project.dto.resp.ProjectReportRespDTO;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * green-report 服务 - 山西可研项目结果查询
 */
@FeignClient(name = "green-product-api", contextId = "productProjectReportApi", url = "http://172.16.14.71:10004")
public interface ProductProjectReportApi {

    @ApiOperation("查询项目报告")
    @GetMapping({"/rpc-api/wind/project/report/get/{projectId}"})
    CommonResult<ProjectReportRespDTO> getByProjectId(@PathVariable("projectId") Long projectId);

}