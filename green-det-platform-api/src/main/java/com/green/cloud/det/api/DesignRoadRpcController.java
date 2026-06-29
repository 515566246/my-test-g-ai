package com.green.cloud.det.api;

import com.green.cloud.det.api.DesignRoadRpcApi;
import com.green.cloud.det.api.dto.req.DesignRoadCreateReqDTO;
import com.green.cloud.det.api.dto.req.DesignRoadMainCreateReqDTO;
import com.green.cloud.det.api.dto.req.DesignRoadMainUpdateReqDTO;
import com.green.cloud.det.api.dto.req.DesignRoadTypeCreateReqDTO;
import com.green.cloud.det.api.dto.req.DesignRoadTypeUpdateReqDTO;
import com.green.cloud.det.api.dto.req.DesignRoadUpdateReqDTO;
import com.green.cloud.det.api.dto.resp.DesignRoadMainRespDTO;
import com.green.cloud.det.api.dto.resp.DesignRoadRespDTO;
import com.green.cloud.det.api.dto.resp.DesignRoadTypeRespDTO;
import com.green.cloud.det.api.dto.resp.EarthworkVolumeItemDTO;
import com.green.cloud.det.service.DesignRoadService;
import com.green.cloud.framework.common.pojo.CommonResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * RPC服务 - 道路设计
 */
@Slf4j
@RestController
@RequiredArgsConstructor
public class DesignRoadRpcController implements DesignRoadRpcApi {

    private final DesignRoadService designRoadService;

    // ========== 道路设计（主表+子表一起操作） ==========

    @Override
    public CommonResult<Long> createDesignRoad(DesignRoadCreateReqDTO createReqDTO) {
        Long id = designRoadService.createDesignRoad(createReqDTO);
        return CommonResult.success(id);
    }

    @Override
    public CommonResult<Boolean> updateDesignRoad(DesignRoadUpdateReqDTO updateReqDTO) {
        designRoadService.updateDesignRoad(updateReqDTO);
        return CommonResult.success(true);
    }

    @Override
    public CommonResult<DesignRoadRespDTO> getDesignRoadByProjectId(Long projectId) {
        DesignRoadRespDTO respDTO = designRoadService.getDesignRoadByProjectId(projectId);
        return CommonResult.success(respDTO);
    }

    @Override
    public CommonResult<List<EarthworkVolumeItemDTO>> uploadEarthworkXls(MultipartFile file) {
        List<EarthworkVolumeItemDTO> list = designRoadService.uploadEarthworkXls(file);
        return CommonResult.success(list);
    }

    // ========== 道路类型（单独删除） ==========

    @Override
    public CommonResult<Boolean> deleteDesignRoadType(Long id) {
        designRoadService.deleteDesignRoadType(id);
        return CommonResult.success(true);
    }

    // ========== 道路主表（内部复用） ==========

    @Override
    public CommonResult<Long> createDesignRoadMain(DesignRoadMainCreateReqDTO createReqDTO) {
        Long id = designRoadService.createDesignRoadMain(createReqDTO);
        return CommonResult.success(id);
    }

    @Override
    public CommonResult<Boolean> updateDesignRoadMain(DesignRoadMainUpdateReqDTO updateReqDTO) {
        designRoadService.updateDesignRoadMain(updateReqDTO);
        return CommonResult.success(true);
    }

    @Override
    public CommonResult<Boolean> deleteDesignRoadMain(Long id) {
        designRoadService.deleteDesignRoadMain(id);
        return CommonResult.success(true);
    }

    @Override
    public CommonResult<DesignRoadMainRespDTO> getDesignRoadMain(Long id) {
        DesignRoadMainRespDTO respDTO = designRoadService.getDesignRoadMain(id);
        return CommonResult.success(respDTO);
    }

    @Override
    public CommonResult<DesignRoadMainRespDTO> getDesignRoadMainByProjectId(Long projectId) {
        DesignRoadMainRespDTO respDTO = designRoadService.getDesignRoadMainByProjectId(projectId);
        return CommonResult.success(respDTO);
    }

    // ========== 道路类型（内部复用） ==========

    @Override
    public CommonResult<Long> createDesignRoadType(DesignRoadTypeCreateReqDTO createReqDTO) {
        Long id = designRoadService.createDesignRoadType(createReqDTO);
        return CommonResult.success(id);
    }

    @Override
    public CommonResult<Boolean> updateDesignRoadType(DesignRoadTypeUpdateReqDTO updateReqDTO) {
        designRoadService.updateDesignRoadType(updateReqDTO);
        return CommonResult.success(true);
    }

    @Override
    public CommonResult<DesignRoadTypeRespDTO> getDesignRoadType(Long id) {
        DesignRoadTypeRespDTO respDTO = designRoadService.getDesignRoadType(id);
        return CommonResult.success(respDTO);
    }

    @Override
    public CommonResult<List<DesignRoadTypeRespDTO>> getDesignRoadTypeListByMainId(Long designRoadMainId) {
        List<DesignRoadTypeRespDTO> list = designRoadService.getDesignRoadTypeListByMainId(designRoadMainId);
        return CommonResult.success(list);
    }

}
