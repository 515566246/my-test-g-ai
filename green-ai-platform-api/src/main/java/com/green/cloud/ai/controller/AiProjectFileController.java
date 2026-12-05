package com.green.cloud.ai.controller;

import com.green.cloud.ai.api.dto.req.ai.AiProjectFileBatchSetReqVO;
import com.green.cloud.ai.api.dto.req.ai.AiProjectFilePageReqVO;
import com.green.cloud.ai.api.dto.req.ai.AiProjectFileSaveReqVO;
import com.green.cloud.ai.api.dto.resp.ai.AiProjectFileRespDTO;
import com.green.cloud.ai.entity.AiProjectFile;
import com.green.cloud.ai.enums.ProjectStageFileSubEnum;
import com.green.cloud.ai.infrastructure.RouteConstant;
import com.green.cloud.ai.service.AiProjectFileService;
import com.green.cloud.framework.common.exception.ServiceException;
import com.green.cloud.framework.common.pojo.CommonResult;
import com.green.cloud.framework.common.pojo.PageResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.security.PermitAll;
import java.util.List;
import java.util.Map;

/**
 *  控制器
 */
@RestController
@RequestMapping(RouteConstant.API_PREFIX +"/api/aiProjectFile")
@Api(tags = "储备、立项文件管理业务")
@Slf4j
@RequiredArgsConstructor
public class AiProjectFileController {

    private final AiProjectFileService service;

//        @ApiOperation("创建")
//        @PostMapping("/create")
//        @PermitAll
//        public CommonResult<Long> create(@RequestBody AiProjectFile createReqDTO) {
//            Long id = service.createAiProjectFile(createReqDTO);
//            return CommonResult.success(id);
//        }
//
//        @ApiOperation("更新")
//        @PutMapping("/updateEntity")
//        @PermitAll
//        public CommonResult<Boolean> updateEntity(@RequestBody AiProjectFile updateReqDTO) {
//            service.updateAiProjectFile(updateReqDTO);
//            return CommonResult.success(true);
//        }

    @ApiOperation(value = "0.查询流程文件材料类型枚举关系",notes = "[{\"stageCode\":\"PROJECT_INITIATION\",\"stageDesc\":\"项目立项\",\"children\":[{\"fileDesc\":\"立项材料\",\"fileCode\":\"PROJECT_INITIATION_MATERIALS\"},{\"fileDesc\":\"立项上会材料\",\"fileCode\":\"PROJECT_INITIATION_MEETING_MATERIALS\"}]},{\"stageCode\":\"FEASIBILITY_REVIEW\",\"stageDesc\":\"可研审查\",\"children\":[{\"fileDesc\":\"可研材料\",\"fileCode\":\"PROJECT_FEASIBILITY_MATERIALS\"},{\"fileDesc\":\"可研审查材料\",\"fileCode\":\"FEASIBILITY_REVIEW_MATERIALS\"}]},{\"stageCode\":\"INVESTMENT_DECISION\",\"stageDesc\":\"投资决策\",\"children\":[{\"fileDesc\":\"投决材料\",\"fileCode\":\"INVESTMENT_DECISION_MATERIALS\"},{\"fileDesc\":\"投决上会材料\",\"fileCode\":\"INVESTMENT_DECISION_MEETING_MATERIALS\"}]}]")
    @GetMapping("/projectStageFileEnum")
    @PermitAll
    public CommonResult< List<Map<String, Object>>> projectFileEnum() {
        List<Map<String, Object>> maps = ProjectStageFileSubEnum.buildDictTree();
        return CommonResult.success(maps);
    }

    @ApiOperation("1. 根据项目ID和阶段查询文件列表")
    @GetMapping("/list-by-project")
    @PermitAll
    public CommonResult<List<AiProjectFileRespDTO>> listByProject(
            @RequestParam("aiProjectId") Long aiProjectId,
            @RequestParam(value = "firstBusinessTitle", required = false) String firstBusinessTitle,
            @RequestParam(value = "projectStage", required = false) String projectStage) {
        List<AiProjectFileRespDTO> list = service.getListByProjectIdAndStage(aiProjectId, projectStage, firstBusinessTitle);
        return CommonResult.success(list);
    }

    @ApiOperation("1.1 根据项目ID,一级文件类型,二级业务标题，configDataParentId初始化数据")
    @GetMapping("/init-by-configDataParentId")
    @PermitAll
    public CommonResult<List<AiProjectFileRespDTO>> initByConfigDataParentId(
            @RequestParam("aiProjectId") Long aiProjectId,
            @RequestParam("firstBusinessTitle") String firstBusinessTitle,
            @RequestParam("secondaryBusinessTitle") String secondaryBusinessTitle,
            @RequestParam("configDataParentId") Long configDataParentId) {
        List<AiProjectFileRespDTO> list = service.initByConfigDataParentId(aiProjectId, firstBusinessTitle,secondaryBusinessTitle,configDataParentId);
        return CommonResult.success(list);
    }


    @ApiOperation("5. 批量新增上传文件")
    @PostMapping("/upload-batch")
    @PermitAll
    public CommonResult<List<Long>> uploadFileBatch(@RequestBody List<AiProjectFileSaveReqVO> createReqList,
                                                    @RequestParam(value = "projectStage", required = false) String projectStage) {
        String stage = (projectStage == null || projectStage.trim().isEmpty()) ? null : projectStage.trim();
        if (createReqList != null) {
            for (AiProjectFileSaveReqVO reqVO : createReqList) {
                if (reqVO.getProjectStage() == null || reqVO.getProjectStage().trim().isEmpty()) {
                    reqVO.setProjectStage(stage);
                }
            }
        }
        return CommonResult.success(service.createAiProjectFileBatch(createReqList));
    }

    @ApiOperation("6. 批量修改文件信息")
    @PutMapping("/update-batch")
    @PermitAll
    public CommonResult<Boolean> updateFileBatch(@RequestBody List<AiProjectFileSaveReqVO> updateReqList) {
        service.updateAiProjectFileBatch(updateReqList);
        return CommonResult.success(true);
    }


    @ApiOperation("2. 新增上传文件")
    @PostMapping("/upload")
    @PermitAll
    public CommonResult<Long> uploadFile(@RequestBody AiProjectFileSaveReqVO createReqVO) {
        return CommonResult.success(service.createAiProjectFile(createReqVO));
    }

    @ApiOperation("3. 修改文件信息")
    @PutMapping("/update")
    @PermitAll
    public CommonResult<Boolean> updateFile(@RequestBody AiProjectFileSaveReqVO updateReqVO) {
        service.updateAiProjectFile(updateReqVO);
        return CommonResult.success(true);
    }


    @ApiOperation("4 删除数据-删除文件类型以及类型下没有文件时调用！！")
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



    @ApiOperation("3. 分配任务人")
    @PutMapping("/assign")
    @PermitAll
    public CommonResult<Boolean> assignTask(@RequestBody AiProjectFileSaveReqVO assignReqVO) {
        // 确保传入了ID
        if (assignReqVO.getId() == null) {
            throw new ServiceException(400,"分配任务时ID不能为空");
        }
        service.updateAiProjectFile(assignReqVO);
        return CommonResult.success(true);
    }

    @ApiOperation("批量设置任务及通知时间")
    @PutMapping("/batch-set-task")
    @PermitAll
    public CommonResult<Boolean> batchSetTask(@RequestBody AiProjectFileBatchSetReqVO reqVO) {
        service.batchSetTaskAndNotification(reqVO);
        return CommonResult.success(true);
    }
    @ApiOperation("7. 触发文件自动生成")
    @PutMapping("/trigger-generate")
    @PermitAll
    public CommonResult<Boolean> triggerGenerate(@RequestParam("id") Long id) {
        service.startGenerate(id);
        return CommonResult.success(true);
    }

    @ApiOperation("8. 重新生成文件 (用于失败后重试)")
    @PutMapping("/retry-generate")
    @PermitAll
    public CommonResult<Boolean> retryGenerate(@RequestParam("id") Long id) {
        service.startGenerate(id); // 逻辑通用，复用方法
        return CommonResult.success(true);
    }

//    @ApiOperation("【内部接口】接收计算引擎的生成结果回调")
//    @PostMapping("/callback")
//    @PermitAll // 或者做签名校验，防止恶意调用
//    public CommonResult<String> handleGenerateCallback(@RequestBody GenerateCallbackReqVO reqVO) {
//        // reqVO 包含: taskId, fileUrlList, errorMsg
//        service.handleGenerateCallback(reqVO.getTaskId(), reqVO.getFileUrlList(), reqVO.getErrorMsg());
//        return CommonResult.success("ok");
//    }
}