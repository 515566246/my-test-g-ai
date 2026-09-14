package com.green.cloud.ai.domain.rpc;

import com.green.cloud.ai.api.dto.resp.ReportParamResultDTO;
import com.green.cloud.framework.common.pojo.CommonResult;
import com.green.cloud.sx.dto.SxProjectResultDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;

/**
 * green-report 服务 - 山西可研项目结果查询
 */
@FeignClient(name = "green-report-api", contextId = "reportSxResultApi", url = "http://172.16.14.71:10002")
public interface ReportSxResultApi {
    //通过可研项目iD 获取主要信息参数
    @GetMapping("/rpc-api/report/sx/project/{projectId}/result")
    CommonResult<SxProjectResultDTO> getSxProjectResult(@PathVariable("projectId") Long projectId);
    //通过可研项目iD 获取所有参数
    @GetMapping("/project/listReportParamResult/{projectId}")
    CommonResult<List<ReportParamResultDTO>> listReportParamResult(@PathVariable("projectId") Long projectId);

    //通过可研项目iD和参数名称获取参数
    @PostMapping("/rpc-api/report/sx/project/listReportParamResultByParamNames/{projectId}")
    CommonResult<Map<String, String>> listReportParamResultByParamNames(
            @PathVariable("projectId") Long projectId,
            @RequestParam("paramNames") List<String> paramNames);

}