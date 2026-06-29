package com.green.cloud.ai.controller.admin;

import com.green.cloud.ai.api.dto.req.DesignRoadCreateReqDTO;
import com.green.cloud.ai.api.dto.req.DesignRoadUpdateReqDTO;
import com.green.cloud.ai.api.dto.req.RoadProfileElevationImportDTO;
import com.green.cloud.ai.api.dto.resp.DesignRoadRespDTO;
import com.green.cloud.ai.api.dto.resp.EarthworkVolumeItemDTO;
import com.green.cloud.ai.infrastructure.RouteConstant;
import com.green.cloud.ai.service.DesignRoadService;
import com.green.cloud.framework.common.pojo.CommonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping(RouteConstant.AI + "/design-road")
@Api(tags = "项目道路设计信息")
@Slf4j
public class ProjectDetInfoDesignRoadController {

    @Autowired
    private DesignRoadService designRoadService;
    // ========== 道路设计（主表+子表一起操作） ==========

    @ApiOperation(value = "创建道路设计")
    @PostMapping("/create")
    public CommonResult<Long> createDesignRoad(@RequestBody DesignRoadCreateReqDTO createReqDTO) {
        Long id = designRoadService.createDesignRoad(createReqDTO);
        return CommonResult.success(id);
    }

    @ApiOperation(value = "更新道路设计")
    @PutMapping("/update")
    public CommonResult<Boolean> updateDesignRoad(@RequestBody DesignRoadUpdateReqDTO updateReqDTO) {
        designRoadService.updateDesignRoad(updateReqDTO);
        return CommonResult.success(true);
    }

    @ApiOperation(value = "根据项目ID获取道路设计")
    @GetMapping("/get-by-project")
    public CommonResult<DesignRoadRespDTO> getDesignRoadByProjectId(@RequestParam("projectId") Long projectId) {
        DesignRoadRespDTO respDTO = designRoadService.getDesignRoadByProjectId(projectId);
        return CommonResult.success(respDTO);
    }

    @ApiOperation(value = "根据项目ID和道路名称获取设计数据")
    @GetMapping("/getByRoadTypeId")
    public CommonResult<Map<String, String>> getDesignRoadByProjectIdAndRoadName(@RequestParam("roadTypeId") Long roadTypeId
            , @RequestParam("roadName") String roadName) {
        Map<String, String> result = designRoadService.getDesignRoadByProjectIdAndRoadName(roadTypeId, roadName);
        return CommonResult.success(result);
    }


    @ApiOperation(value = "上传土石方Excel文件")
    @PostMapping("/upload-earthwork-xls")
    public CommonResult<List<EarthworkVolumeItemDTO>> uploadEarthworkXls(@RequestPart("file") MultipartFile file) {
        List<EarthworkVolumeItemDTO> list = designRoadService.uploadEarthworkXls(file);
        return CommonResult.success(list);
    }

    @ApiOperation(value = "导入道路纵断高程")
    @PostMapping("/import-profile-elevation")
    public CommonResult<List<RoadProfileElevationImportDTO>> importRoadProfileElevation(@RequestPart("file") MultipartFile file) {
        List<RoadProfileElevationImportDTO> list = designRoadService.importRoadProfileElevation(file);
        return CommonResult.success(list);
    }

    // ========== 道路类型（单独删除） ==========

    @ApiOperation(value = "删除道路类型")
    @DeleteMapping("/type/delete")
    public CommonResult<Boolean> deleteDesignRoadType(@RequestParam("id") Long id) {
        designRoadService.deleteDesignRoadType(id);
        return CommonResult.success(true);
    }

    // ========== 道路主表（内部复用） ==========
}
