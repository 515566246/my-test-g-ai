package com.green.cloud.ai.controller.admin;

import com.green.cloud.ai.infrastructure.RouteConstant;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(RouteConstant.AI +"/upload/file")
@Api(tags = "上传xls获取文件内容接口")
@Slf4j
public class ProjectUploadFileController {

//    @Autowired
//    private  DesignRoadService designRoadService;
//    @Autowired
//    private  DesignTurbineFoundationService designTurbineFoundationService;
//
//    @ApiOpera/*tion(value = "上传土石方Excel文件")
//    @PostMapping("/design-road/upload-earthwork-xls")
//    public CommonResult<List<EarthworkVolumeItemDTO>> uploadEarthworkXls(@RequestPart("file") MultipartFile file) {
//        List<EarthworkVolumeItemDTO> list = designRoadService.uploadEarthworkXls(file);
//        return CommonResult.success(list);
////    }
//
//    @ApiOperation(value = "导入道路纵断高程")
//    @PostMapping("/design-road/import-profile-elevation")
//    public CommonResult<List<RoadProfileElevationImportDTO>> importRoadProfileElevation(@RequestPart("file") MultipartFile file) {
//        List<RoadProfileElevationImportDTO> list = designRoadService.importRoadProfileElevation(file);
//        return CommonResult.success(list);
//    }
//
//    @ApiOperation("上传关键数据xls解析")
//    @PostMapping("/design-road/import-keyData")
//    public CommonResult<KeyDataDTO> uploadKeyDataXls(MultipartFile file) {
//        KeyDataDTO keyDataDTO = designTurbineFoundationService.uploadKeyDataXls(file);
//        return CommonResult.success(keyDataDTO);
//    }*/
}
