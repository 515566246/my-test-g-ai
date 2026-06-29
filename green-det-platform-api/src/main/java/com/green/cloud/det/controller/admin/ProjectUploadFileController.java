package com.green.cloud.det.controller.admin;

import com.green.cloud.det.api.dto.req.KeyDataDTO;
import com.green.cloud.det.api.dto.req.RoadProfileElevationImportDTO;
import com.green.cloud.det.api.dto.resp.EarthworkVolumeItemDTO;
import com.green.cloud.det.infrastructure.RouteConstant;
import com.green.cloud.det.service.DesignRoadService;
import com.green.cloud.det.service.DesignTurbineFoundationService;
import com.green.cloud.framework.common.pojo.CommonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping(RouteConstant.DET +"/upload/file")
@Api(tags = "上传xls获取文件内容接口")
@Slf4j
public class ProjectUploadFileController {

    @Autowired
    private  DesignRoadService designRoadService;
    @Autowired
    private  DesignTurbineFoundationService designTurbineFoundationService;

    @ApiOperation(value = "上传土石方Excel文件")
    @PostMapping("/design-road/upload-earthwork-xls")
    public CommonResult<List<EarthworkVolumeItemDTO>> uploadEarthworkXls(@RequestPart("file") MultipartFile file) {
        List<EarthworkVolumeItemDTO> list = designRoadService.uploadEarthworkXls(file);
        return CommonResult.success(list);
    }

    @ApiOperation(value = "导入道路纵断高程")
    @PostMapping("/design-road/import-profile-elevation")
    public CommonResult<List<RoadProfileElevationImportDTO>> importRoadProfileElevation(@RequestPart("file") MultipartFile file) {
        List<RoadProfileElevationImportDTO> list = designRoadService.importRoadProfileElevation(file);
        return CommonResult.success(list);
    }

    @ApiOperation("上传关键数据xls解析")
    @PostMapping("/design-road/import-keyData")
    public CommonResult<KeyDataDTO> uploadKeyDataXls(MultipartFile file) {
        KeyDataDTO keyDataDTO = designTurbineFoundationService.uploadKeyDataXls(file);
        return CommonResult.success(keyDataDTO);
    }
}
