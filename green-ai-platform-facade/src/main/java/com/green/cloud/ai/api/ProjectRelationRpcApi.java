package com.green.cloud.ai.api;

import com.green.cloud.ai.ApiConstants;
import com.green.cloud.ai.api.dto.resp.ProjectRelationRespDTO;
import com.green.cloud.framework.common.pojo.CommonResult;
import io.swagger.annotations.ApiOperation;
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

    /**
     * 通过其他平台的项目 id 查询陕西平台的项目 id 数据
     * @param reportProjectId
     * @return
     */
    @GetMapping(PREFIX + "/get-by-report-project-id")
    @ApiOperation("根据可研项目ID查询关联关系(取最新一条,无关联返回null)")
    CommonResult<ProjectRelationRespDTO> getByReportProjectId(@RequestParam("reportProjectId") Long reportProjectId);

    /**
     * 创建项目关联关系
     * @param aiProjectId
     * @param wuhuanProjectId
     * @return
     */
    @GetMapping(PREFIX + "/create-project-relation")
    @ApiOperation("创建项目关联关系(AI项目ID + 外部平台项目ID)")
    CommonResult<Boolean> createProjectRelation(@RequestParam("aiProjectId") Long aiProjectId, @RequestParam("wuhuanProjectId") Long wuhuanProjectId);
}
