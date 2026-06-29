package com.green.cloud.det.controller.admin;

import com.green.cloud.det.api.dto.req.KeyDataDTO;
import com.green.cloud.det.api.dto.req.RoadProfileElevationImportDTO;
import com.green.cloud.det.controller.admin.reqdto.DetNewFileProcessSaveReqDTO;
import com.green.cloud.det.controller.admin.respdto.DetNewFileProcessRespDTO;
import com.green.cloud.det.infrastructure.RouteConstant;
import com.green.cloud.det.service.DesignTurbineFoundationService;
import com.green.cloud.det.service.DetNewFileProcessService;
import com.green.cloud.framework.common.pojo.CommonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.security.PermitAll;
import java.util.List;

@RestController
@RequestMapping(RouteConstant.DET + "/big/file")
@Api(tags = "上传大文件接口")
@Slf4j
public class ProjectBigNewFileController {

    @Autowired
    private DetNewFileProcessService detNewFileProcessService;

    @ApiOperation(value = "保存文件处理数据")
    @PostMapping("/saveDetNewFileProcess")
    public CommonResult<Boolean> saveDetNewFileProcess(@RequestBody DetNewFileProcessSaveReqDTO reqDTO) {
        detNewFileProcessService.saveDetNewFileProcess(reqDTO);
        return CommonResult.success(Boolean.TRUE);
    }

    @ApiOperation(value = "删除文件")
    @DeleteMapping("/deleteById")
    public CommonResult<Boolean> deleteById(@RequestParam(value = "id") Long id) {
        detNewFileProcessService.removeById(id);
        return CommonResult.success(Boolean.TRUE);
    }

    @ApiOperation(value = "获取文件列表项目 id 和类型维度")
    @GetMapping("/getFileListByProjectIdAndType")
    public CommonResult<List<DetNewFileProcessRespDTO>> getFileListByProjectIdAndType(
            @RequestParam(value = "projectId") Long projectId
            , @RequestParam(value = "type") Long type) {
        return CommonResult.success(detNewFileProcessService.getFileListByProjectIdAndType(projectId, type));
    }


}
