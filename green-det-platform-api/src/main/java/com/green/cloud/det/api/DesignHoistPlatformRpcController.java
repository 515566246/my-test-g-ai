package com.green.cloud.det.api;

import com.green.cloud.det.api.DesignHoistPlatformRpcApi;
import com.green.cloud.det.api.dto.req.DesignHoistPlatformCreateReqDTO;
import com.green.cloud.det.api.dto.req.DesignHoistPlatformUpdateReqDTO;
import com.green.cloud.det.api.dto.resp.DesignHoistPlatformRespDTO;
import com.green.cloud.det.service.DesignHoistPlatformService;
import com.green.cloud.framework.common.pojo.CommonResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * RPC服务 - 吊装平台设计
 */
@Slf4j
@RestController
@RequiredArgsConstructor
public class DesignHoistPlatformRpcController implements DesignHoistPlatformRpcApi {

    private final DesignHoistPlatformService designHoistPlatformService;

    @Override
    public CommonResult<Long> createDesignHoistPlatform(DesignHoistPlatformCreateReqDTO createReqDTO) {
        Long id = designHoistPlatformService.createDesignHoistPlatform(createReqDTO);
        return CommonResult.success(id);
    }

    @Override
    public CommonResult<Boolean> updateDesignHoistPlatform(DesignHoistPlatformUpdateReqDTO updateReqDTO) {
        designHoistPlatformService.updateDesignHoistPlatform(updateReqDTO);
        return CommonResult.success(true);
    }

    @Override
    public CommonResult<Boolean> deleteDesignHoistPlatform(Long id) {
        designHoistPlatformService.deleteDesignHoistPlatform(id);
        return CommonResult.success(true);
    }

    @Override
    public CommonResult<DesignHoistPlatformRespDTO> getDesignHoistPlatform(Long id) {
        DesignHoistPlatformRespDTO respDTO = designHoistPlatformService.getDesignHoistPlatform(id);
        return CommonResult.success(respDTO);
    }

    @Override
    public CommonResult<List<DesignHoistPlatformRespDTO>> getDesignHoistPlatformListByProjectId(Long projectId) {
        List<DesignHoistPlatformRespDTO> list = designHoistPlatformService.getDesignHoistPlatformListByProjectId(projectId);
        return CommonResult.success(list);
    }

}
