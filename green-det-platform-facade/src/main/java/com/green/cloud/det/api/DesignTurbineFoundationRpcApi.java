package com.green.cloud.det.api;

import com.green.cloud.det.ApiConstants;
import com.green.cloud.det.api.dto.req.DesignTurbineFoundationCreateReqDTO;
import com.green.cloud.det.api.dto.req.DesignTurbineFoundationUpdateReqDTO;
import com.green.cloud.det.api.dto.req.KeyDataDTO;
import com.green.cloud.det.api.dto.resp.DesignTurbineFoundationRespDTO;
import com.green.cloud.det.api.dto.resp.EarthworkVolumeItemDTO;
import com.green.cloud.framework.common.pojo.CommonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.Valid;
import java.util.List;

/**
 * RPC服务 - 风机基础设计
 */
@FeignClient(name = ApiConstants.NAME)
@Api(tags = "RPC 服务 - 风机基础设计")
public interface DesignTurbineFoundationRpcApi {

    String PREFIX = ApiConstants.PREFIX + "/design/turbine-foundation";

    // ========== 组合接口（主表+子表一起提交） ==========

    @ApiOperation("创建风机基础（多个方案一起提交）")
    @PostMapping(PREFIX + "/create")
    CommonResult<Long> createDesignTurbineFoundation(@Valid @RequestBody DesignTurbineFoundationCreateReqDTO createReqDTO);

    @ApiOperation("更新风机基础（批量更新方案）")
    @PutMapping(PREFIX + "/update")
    CommonResult<Boolean> updateDesignTurbineFoundation(@Valid @RequestBody DesignTurbineFoundationUpdateReqDTO updateReqDTO);

    @ApiOperation("通过项目ID获取风机基础（返回所有方案按schemeOrder排序）")
    @GetMapping(PREFIX + "/get-by-project")
    CommonResult<DesignTurbineFoundationRespDTO> getDesignTurbineFoundationByProjectId(@RequestParam("projectId") Long projectId);

    @ApiOperation("删除风机基础方案")
    @DeleteMapping(PREFIX + "/type/delete")
    CommonResult<Boolean> deleteDesignTurbineFoundationType(@RequestParam("id") Long id);

    // ========== XLS解析接口 ==========

    @ApiOperation("上传关键数据xls解析")
    @PostMapping(PREFIX + "/upload-key-data-xls")
    CommonResult<KeyDataDTO> uploadKeyDataXls(@RequestPart("file") MultipartFile file);

    @ApiOperation("上传土石方量xls解析")
    @PostMapping(PREFIX + "/upload-earthwork-xls")
    CommonResult<List<EarthworkVolumeItemDTO>> uploadEarthworkXls(@RequestPart("file") MultipartFile file);

}
