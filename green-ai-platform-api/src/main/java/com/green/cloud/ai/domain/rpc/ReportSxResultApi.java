package com.green.cloud.ai.domain.rpc;

import com.green.cloud.ai.api.dto.resp.ReportParamResultDTO;
import com.green.cloud.ai.api.dto.resp.SxProjectResultDTO;
import com.green.cloud.framework.common.pojo.CommonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

/**
 * green-report 服务 - 山西可研项目结果查询
 */
@FeignClient(name = "green-report-api", contextId = "reportSxResultApi",url = "http://172.16.14.71:10002")
public interface ReportSxResultApi {

    @GetMapping("/rpc-api/report/sx/project/{projectId}/result")
    CommonResult<SxProjectResultDTO> getSxProjectResult(@PathVariable("projectId") Long projectId);

    @GetMapping("/project/listReportParamResult/{projectId}")
    CommonResult<List<ReportParamResultDTO>> listReportParamResult(@PathVariable("projectId") Long projectId);

}
