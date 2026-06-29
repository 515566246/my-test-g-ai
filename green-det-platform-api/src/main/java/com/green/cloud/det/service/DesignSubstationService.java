package com.green.cloud.det.service;

import com.green.cloud.det.api.dto.req.DesignSubstationCreateReqDTO;
import com.green.cloud.det.api.dto.req.DesignSubstationMainCreateReqDTO;
import com.green.cloud.det.api.dto.req.DesignSubstationMainUpdateReqDTO;
import com.green.cloud.det.api.dto.req.DesignSubstationTypeCreateReqDTO;
import com.green.cloud.det.api.dto.req.DesignSubstationTypeUpdateReqDTO;
import com.green.cloud.det.api.dto.req.DesignSubstationUpdateReqDTO;
import com.green.cloud.det.api.dto.resp.DesignSubstationMainRespDTO;
import com.green.cloud.det.api.dto.resp.DesignSubstationRespDTO;
import com.green.cloud.det.api.dto.resp.DesignSubstationTypeRespDTO;
import java.util.List;

/**
 * 升压站设计服务接口
 */
public interface DesignSubstationService {

    // ========== 升压站设计（主表+子表一起操作） ==========

    /**
     * 创建升压站设计（主表+子表一起提交）
     */
    Long createDesignSubstation(DesignSubstationCreateReqDTO createReqDTO);

    /**
     * 更新升压站设计（主表+子表一起提交）
     */
    void updateDesignSubstation(DesignSubstationUpdateReqDTO updateReqDTO);

    /**
     * 通过项目ID获取升压站设计（主表+子表）
     */
    DesignSubstationRespDTO getDesignSubstationByProjectId(Long projectId);

    // ========== 升压站主表 ==========

    /**
     * 创建升压站主表
     */
    Long createDesignSubstationMain(DesignSubstationMainCreateReqDTO createReqDTO);

    /**
     * 更新升压站主表
     */
    void updateDesignSubstationMain(DesignSubstationMainUpdateReqDTO updateReqDTO);

    /**
     * 删除升压站主表
     */
    void deleteDesignSubstationMain(Long id);

    /**
     * 获取升压站主表
     */
    DesignSubstationMainRespDTO getDesignSubstationMain(Long id);

    /**
     * 获取项目升压站主表
     */
    DesignSubstationMainRespDTO getDesignSubstationMainByProjectId(Long projectId);

    // ========== 升压站类型 ==========

    /**
     * 创建升压站类型
     */
    Long createDesignSubstationType(DesignSubstationTypeCreateReqDTO createReqDTO);

    /**
     * 更新升压站类型
     */
    void updateDesignSubstationType(DesignSubstationTypeUpdateReqDTO updateReqDTO);

    /**
     * 删除升压站类型
     */
    void deleteDesignSubstationType(Long id);

    /**
     * 获取升压站类型
     */
    DesignSubstationTypeRespDTO getDesignSubstationType(Long id);

    /**
     * 获取升压站主表下的升压站类型列表
     */
    List<DesignSubstationTypeRespDTO> getDesignSubstationTypeListByMainId(Long designSubstationMainId);

}
