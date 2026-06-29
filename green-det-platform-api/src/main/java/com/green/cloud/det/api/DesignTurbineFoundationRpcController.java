package com.green.cloud.det.api;

import com.green.cloud.det.api.dto.req.*;
import com.green.cloud.det.api.dto.resp.DesignTurbineFoundationRespDTO;
import com.green.cloud.det.api.dto.resp.DesignTurbineFoundationTypeRespDTO;
import com.green.cloud.det.api.dto.resp.EarthworkVolumeItemDTO;
import com.green.cloud.det.service.DesignTurbineFoundationService;
import com.green.cloud.framework.common.pojo.CommonResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * RPC服务 - 风机基础设计
 */
@Slf4j
@RestController
@RequiredArgsConstructor
public class DesignTurbineFoundationRpcController implements DesignTurbineFoundationRpcApi {

    private final DesignTurbineFoundationService designTurbineFoundationService;

    // ========== 组合接口 ==========

    @Override
    public CommonResult<Long> createDesignTurbineFoundation(DesignTurbineFoundationCreateReqDTO createReqDTO) {
        Long projectId = designTurbineFoundationService.createDesignTurbineFoundation(createReqDTO);
        return CommonResult.success(projectId);
    }

    @Override
    public CommonResult<Boolean> updateDesignTurbineFoundation(DesignTurbineFoundationUpdateReqDTO updateReqDTO) {
        designTurbineFoundationService.updateDesignTurbineFoundation(updateReqDTO); 
        return CommonResult.success(true);
    }

    @Override
    public CommonResult<DesignTurbineFoundationRespDTO> getDesignTurbineFoundationByProjectId(Long projectId) {
        DesignTurbineFoundationRespDTO respDTO = designTurbineFoundationService.getDesignTurbineFoundationByProjectId(projectId);
        return CommonResult.success(respDTO);
    }

    @Override
    public CommonResult<Boolean> deleteDesignTurbineFoundationType(Long id) {
        designTurbineFoundationService.deleteDesignTurbineFoundationType(id);
        return CommonResult.success(true);
    }

    // ========== XLS解析 ==========

    @Override
    public CommonResult<KeyDataDTO> uploadKeyDataXls(MultipartFile file) {
        KeyDataDTO keyDataDTO = designTurbineFoundationService.uploadKeyDataXls(file);
        return CommonResult.success(keyDataDTO);
    }

    @Override
    public CommonResult<List<EarthworkVolumeItemDTO>> uploadEarthworkXls(MultipartFile file) {
        List<EarthworkVolumeItemDTO> result = designTurbineFoundationService.uploadEarthworkXls(file);
        return CommonResult.success(result);
    }

}
