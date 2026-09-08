package com.green.cloud.ai.domain.rpc;

import com.green.cloud.ai.api.dto.resp.SxProjectResultDTO;
import com.green.cloud.framework.common.pojo.CommonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * green-report 服务 - 山西可研项目结果查询
 */
@FeignClient(name = "green-report-api", contextId = "reportSxResultApi")
public interface ReportSxResultApi {

    @GetMapping("/rpc-api/report/sx/project/{projectId}/result")
    CommonResult<SxProjectResultDTO> getSxProjectResult(@PathVariable("projectId") Long projectId);
}
