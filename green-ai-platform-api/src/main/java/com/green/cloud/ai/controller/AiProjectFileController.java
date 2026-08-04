package com.green.cloud.ai.controller;

import com.green.cloud.ai.api.dto.req.ai.AiProjectFilePageReqVO;
import com.green.cloud.ai.api.dto.req.ai.AiProjectFileSaveReqVO;
import com.green.cloud.ai.api.dto.resp.ai.AiProjectFileRespDTO;
import com.green.cloud.ai.entity.AiProjectFile;
import com.green.cloud.ai.service.AiProjectFileService;
import com.green.cloud.framework.common.pojo.CommonResult;
import com.green.cloud.framework.common.pojo.PageResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.security.PermitAll;
import java.util.List;

/**
 *  控制器
 */
@RestController
@RequestMapping("/api/aiProjectFile")
@Api(tags = "储备、立项文件管理业务")
@Slf4j
@RequiredArgsConstructor
public class AiProjectFileController {

        private final AiProjectFileService service;

        @ApiOperation("创建")
        @PostMapping("/create")
        @PermitAll
        public CommonResult<Long> create(@RequestBody AiProjectFile createReqDTO) {
            Long id = service.createAiProjectFile(createReqDTO);
            return CommonResult.success(id);
        }

        @ApiOperation("更新")
        @PutMapping("/updateEntity")
        @PermitAll
        public CommonResult<Boolean> updateEntity(@RequestBody AiProjectFile updateReqDTO) {
            service.updateAiProjectFile(updateReqDTO);
            return CommonResult.success(true);
        }

        @ApiOperation("删除")
        @DeleteMapping("/delete")
        public CommonResult<Boolean> delete(@RequestParam("id") Long id) {
            service.deleteAiProjectFile(id);
            return CommonResult.success(true);
        }

        @ApiOperation("获取详情")
        @GetMapping("/get")
        @PermitAll
        public CommonResult<AiProjectFile> get(@RequestParam("id") Long id) {
                AiProjectFile respDTO = service.getAiProjectFile(id);
            return CommonResult.success(respDTO);
        }

        @ApiOperation("分页查询")
        @GetMapping("/page")
        @PermitAll
        public CommonResult<PageResult<AiProjectFileRespDTO>> page(AiProjectFilePageReqVO pageReqDTO) {
            PageResult<AiProjectFileRespDTO> pageResult = service.getAiProjectFilePage(pageReqDTO);
            return CommonResult.success(pageResult);
        }


    @ApiOperation("1. 新增上传文件")
    @PostMapping("/upload")
    @PermitAll
    public CommonResult<Long> uploadFile(@RequestBody AiProjectFileSaveReqVO createReqVO) {
        return CommonResult.success(service.createAiProjectFile(createReqVO));
    }

    @ApiOperation("2. 修改文件信息")
    @PutMapping("/update")
    @PermitAll
    public CommonResult<Boolean> updateFile(@RequestBody AiProjectFileSaveReqVO updateReqVO) {
        service.updateAiProjectFile(updateReqVO);
        return CommonResult.success(true);
    }

    @ApiOperation("3. 分配任务人")
    @PutMapping("/assign")
    @PermitAll
    public CommonResult<Boolean> assignTask(@RequestBody AiProjectFileSaveReqVO assignReqVO) {
        // 确保传入了ID
        if (assignReqVO.getId() == null) {
            throw new IllegalArgumentException("分配任务时ID不能为空");
        }
        service.updateAiProjectFile(assignReqVO);
        return CommonResult.success(true);
    }

    @ApiOperation("4. 根据项目ID和阶段查询文件列表")
    @GetMapping("/list-by-project")
    @PermitAll
    public CommonResult<List<AiProjectFileRespDTO>> listByProject(
            @RequestParam("aiProjectId") Long aiProjectId,
            @RequestParam(value = "projectStage", required = false) String projectStage) {
        List<AiProjectFileRespDTO> list = service.getListByProjectIdAndStage(aiProjectId, projectStage);
        return CommonResult.success(list);
    }
}