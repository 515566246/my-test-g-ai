package com.green.cloud.det.api;

import com.green.cloud.det.api.DesignSubstationRpcApi;
import com.green.cloud.det.api.dto.req.DesignSubstationCreateReqDTO;
import com.green.cloud.det.api.dto.req.DesignSubstationMainCreateReqDTO;
import com.green.cloud.det.api.dto.req.DesignSubstationMainUpdateReqDTO;
import com.green.cloud.det.api.dto.req.DesignSubstationTypeCreateReqDTO;
import com.green.cloud.det.api.dto.req.DesignSubstationTypeUpdateReqDTO;
import com.green.cloud.det.api.dto.req.DesignSubstationUpdateReqDTO;
import com.green.cloud.det.api.dto.resp.DesignSubstationMainRespDTO;
import com.green.cloud.det.api.dto.resp.DesignSubstationRespDTO;
import com.green.cloud.det.api.dto.resp.DesignSubstationTypeRespDTO;
import com.green.cloud.det.service.DesignSubstationService;
import com.green.cloud.framework.common.pojo.CommonResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * RPC服务 - 升压站设计
 */
@Slf4j
@RestController
@RequiredArgsConstructor
public class DesignSubstationRpcController implements DesignSubstationRpcApi {

    private final DesignSubstationService designSubstationService;

    // ========== 升压站设计（主表+子表一起操作） ==========

    @Override
    public CommonResult<Long> createDesignSubstation(DesignSubstationCreateReqDTO createReqDTO) {
        Long id = designSubstationService.createDesignSubstation(createReqDTO);
        return CommonResult.success(id);
    }

    @Override
    public CommonResult<Boolean> updateDesignSubstation(DesignSubstationUpdateReqDTO updateReqDTO) {
        designSubstationService.updateDesignSubstation(updateReqDTO);
        return CommonResult.success(true);
    }

    @Override
    public CommonResult<DesignSubstationRespDTO> getDesignSubstationByProjectId(Long projectId) {
        DesignSubstationRespDTO respDTO = designSubstationService.getDesignSubstationByProjectId(projectId);
        return CommonResult.success(respDTO);
    }

    // ========== 升压站主表 ==========

    @Override
    public CommonResult<Long> createDesignSubstationMain(DesignSubstationMainCreateReqDTO createReqDTO) {
        Long id = designSubstationService.createDesignSubstationMain(createReqDTO);
        return CommonResult.success(id);
    }

    @Override
    public CommonResult<Boolean> updateDesignSubstationMain(DesignSubstationMainUpdateReqDTO updateReqDTO) {
        designSubstationService.updateDesignSubstationMain(updateReqDTO);
        return CommonResult.success(true);
    }

    @Override
    public CommonResult<Boolean> deleteDesignSubstationMain(Long id) {
        designSubstationService.deleteDesignSubstationMain(id);
        return CommonResult.success(true);
    }

    @Override
    public CommonResult<DesignSubstationMainRespDTO> getDesignSubstationMain(Long id) {
        DesignSubstationMainRespDTO respDTO = designSubstationService.getDesignSubstationMain(id);
        return CommonResult.success(respDTO);
    }

    @Override
    public CommonResult<DesignSubstationMainRespDTO> getDesignSubstationMainByProjectId(Long projectId) {
        DesignSubstationMainRespDTO respDTO = designSubstationService.getDesignSubstationMainByProjectId(projectId);
        return CommonResult.success(respDTO);
    }

    // ========== 升压站类型 ==========

    @Override
    public CommonResult<Long> createDesignSubstationType(DesignSubstationTypeCreateReqDTO createReqDTO) {
        Long id = designSubstationService.createDesignSubstationType(createReqDTO);
        return CommonResult.success(id);
    }

    @Override
    public CommonResult<Boolean> updateDesignSubstationType(DesignSubstationTypeUpdateReqDTO updateReqDTO) {
        designSubstationService.updateDesignSubstationType(updateReqDTO);
        return CommonResult.success(true);
    }

    @Override
    public CommonResult<Boolean> deleteDesignSubstationType(Long id) {
        designSubstationService.deleteDesignSubstationType(id);
        return CommonResult.success(true);
    }

    @Override
    public CommonResult<DesignSubstationTypeRespDTO> getDesignSubstationType(Long id) {
        DesignSubstationTypeRespDTO respDTO = designSubstationService.getDesignSubstationType(id);
        return CommonResult.success(respDTO);
    }

    @Override
    public CommonResult<List<DesignSubstationTypeRespDTO>> getDesignSubstationTypeListByMainId(Long designSubstationMainId) {
        List<DesignSubstationTypeRespDTO> list = designSubstationService.getDesignSubstationTypeListByMainId(designSubstationMainId);
        return CommonResult.success(list);
    }

}
