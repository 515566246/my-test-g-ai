package com.green.cloud.det.controller.admin;

import cn.hutool.http.server.HttpServerResponse;
import com.green.cloud.det.infrastructure.RouteConstant;
import com.green.cloud.det.infrastructure.utils.RustfsUtil;
import com.green.cloud.framework.common.pojo.CommonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.security.PermitAll;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.util.Map;

@RestController
@RequestMapping(RouteConstant.DET + "/fs")
@Api(tags = "文件上传相关")
@Slf4j
public class RustfsController {

    @Autowired
    private RustfsUtil rustfsUtil;


    @ApiOperation(value = "通过objectKey获取临时访问地址")
    @GetMapping(value = "/get/object-key/temp-url")
    @PermitAll
    public CommonResult<String> getObjectKeyTempUrl(@RequestParam("objectKey") String objectKey) {
        String tempUrl = rustfsUtil.getTempUrl(objectKey);
        return CommonResult.success(tempUrl);
    }


    @ApiOperation("上传文件-原始文件")
    @PostMapping(value = "/uploadFileToObsMultipartFile")
    @PermitAll
    public CommonResult<RustfsUtil.UploadResult> uploadFileToObsMultipartFile(@RequestPart("file") MultipartFile file, @RequestParam("objectKey") String objectKey) {
        String originalFilename = file.getOriginalFilename();
        String namePrefix = "";
        if (StringUtils.isNotBlank(originalFilename)) {
            namePrefix = originalFilename.substring(originalFilename.lastIndexOf(".") + 1);
            if (StringUtils.isBlank(namePrefix)) {
                return CommonResult.error(500, "文件异常");
            }
        }
        String contentType = file.getContentType();
        long size = file.getSize();
        RustfsUtil.UploadResult uploadResult = null;
        try {

            uploadResult = rustfsUtil.uploadStream(objectKey, file.getInputStream(), contentType, size);
        } catch (IOException e) {
            return CommonResult.error(500, e.getMessage());
        }
        return CommonResult.success(uploadResult);
    }

    @ApiOperation("获取上传文件的 objectKey  -用户相关")
    @GetMapping(value = "/getObjectKeyByUserName")
    public CommonResult<String> getObjectKeyByUserName(@RequestParam("userName") String userName,
                                                       @RequestParam("namePrefix") String namePrefix) {
        String objectKey = RustfsUtil.geUserNameObjectKey(userName, namePrefix);
        return CommonResult.success(objectKey);
    }

    @ApiOperation("获取上传文件的 objectKey  -项目相关")
    @GetMapping(value = "/getObjectKeyByProjectId")
    public CommonResult<String> getObjectKeyByProjectId(@RequestParam("projectId") Long projectId,
                                                        @RequestParam("namePrefix") String namePrefix) {
        String objectKey = RustfsUtil.getProjectObjectKey(projectId, namePrefix);
        return CommonResult.success(objectKey);
    }

    @ApiOperation("根据objectKey下载文件")
    @GetMapping(value = "/download/object-key")
    @PermitAll
    public void downloadFileByObjectKey(@RequestParam("objectKey") String objectKey, HttpServletResponse response) {
        rustfsUtil.getFile(response, objectKey);
    }


    @ApiOperation("获取上传文件的对应文件夹-项目和文件类型维度 ProjectProcessTypeEnum  ")
    @GetMapping(value = "/getDetNewFileByProjectId")
    @PermitAll
    public CommonResult<Map<String,Object>> getDetNewFileByProjectId(@RequestParam("projectName") String projectName,
                                                                     @RequestParam("type") Integer type) {
        Map<String,Object> result = rustfsUtil.getDetNewFileByProjectId(projectName, type);
        return CommonResult.success(result);
    }
}
