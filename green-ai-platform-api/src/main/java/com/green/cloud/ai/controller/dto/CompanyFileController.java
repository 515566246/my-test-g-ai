package com.green.cloud.ai.controller.dto;

import com.green.cloud.ai.api.dto.req.CompanyFileReqDTO;
import com.green.cloud.ai.api.dto.resp.FileRespDTO;
import com.green.cloud.ai.entity.CompanyFile;
import com.green.cloud.ai.service.CompanyFileService;
import com.green.cloud.framework.common.pojo.CommonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * 企业文件管理控制器
 */
@RestController
@RequestMapping("/api/companyFile")
@Api(tags = "企业文件管理")
@Slf4j
@RequiredArgsConstructor
public class CompanyFileController {

    @Autowired
    private  CompanyFileService companyFileService;

    @PostMapping("/add")
    @ApiOperation(value = "新增企业文件")
    public CommonResult<Long> add(@Valid @RequestBody CompanyFileReqDTO companyFileReqDTO) {
        log.info("新增企业文件：{}", companyFileReqDTO);
        return CommonResult.success(companyFileService.saveCompanyFile(companyFileReqDTO));
    }

    @PostMapping("/update")
    @ApiOperation(value = "根据ID修改企业文件信息")
    public CommonResult<Boolean> update(@Valid @RequestBody CompanyFileReqDTO companyFileReqDTO) {
        log.info("修改企业文件：{}", companyFileReqDTO);
        if (companyFileReqDTO.getFileId() == null) {
            return CommonResult.error(500,"文件ID不能为空");
        }
        companyFileService.updateCompanyFile(companyFileReqDTO);
        return  CommonResult.success(true);
    }

    @PostMapping("/delete/{id}")
    @ApiOperation(value = "根据文件ID删除企业文件")
    public CommonResult<Boolean> delete(@PathVariable @ApiParam(value = "文件ID", required = true) Long id) {
        log.info("删除企业文件，ID：{}", id);
       companyFileService.deleteByFileId(id);
        return CommonResult.success(true);
    }


    @GetMapping("/get/{id}")
    @ApiOperation(value = "查询企业文件详情")
    public CommonResult<FileRespDTO> getById(@PathVariable @ApiParam(value = "文件ID", required = true) Long id) {
        log.info("查询企业文件详情，ID：{}", id);
        FileRespDTO companyFileResp = companyFileService.getCompanyFileById(id);
        return CommonResult.success(companyFileResp);
    }

    @GetMapping("/list")
    @ApiOperation(value = "查询企业文件列表")
    public CommonResult<List<FileRespDTO>> list(
            @ApiParam(value = "企业ID") @RequestParam(required = false) Long companyId,
            @ApiParam(value = "业务ID") @RequestParam(required = false) Long businessId,
            @ApiParam(value = "文件大类编码") @RequestParam(required = false) String fileCategoryCode,
            @ApiParam(value = "文件小类型") @RequestParam(required = false) Integer fileType) {
        log.info("查询企业文件列表，companyId：{}，businessId：{}，fileCategoryCode：{}，fileType：{}", 
                companyId, businessId, fileCategoryCode, fileType);
        List<FileRespDTO> list = companyFileService.listByCondition(companyId, businessId, fileCategoryCode, fileType);
        return CommonResult.success(list);
    }


}