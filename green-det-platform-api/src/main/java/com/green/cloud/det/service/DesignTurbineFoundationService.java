package com.green.cloud.det.service;

import com.green.cloud.det.api.dto.req.*;
import com.green.cloud.det.api.dto.resp.DesignTurbineFoundationRespDTO;
import com.green.cloud.det.api.dto.resp.DesignTurbineFoundationTypeRespDTO;
import com.green.cloud.det.api.dto.resp.EarthworkVolumeItemDTO;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 风机基础设计服务接口
 */
public interface DesignTurbineFoundationService {

    // ========== 组合接口（主表+子表一起操作） ==========

    /**
     * 创建风机基础（多个方案一起提交）
     */
    Long createDesignTurbineFoundation(DesignTurbineFoundationCreateReqDTO createReqDTO);

    /**
     * 更新风机基础（批量更新方案）
     */
    void updateDesignTurbineFoundation(DesignTurbineFoundationUpdateReqDTO updateReqDTO);

    /**
     * 通过项目ID获取风机基础（返回所有方案按schemeOrder排序）
     */
    DesignTurbineFoundationRespDTO getDesignTurbineFoundationByProjectId(Long projectId);

    /**
     * 删除风机基础方案
     */
    void deleteDesignTurbineFoundationType(Long id);

    // ========== XLS解析 ==========

    /**
     * 上传关键数据xls解析
     */
    KeyDataDTO uploadKeyDataXls(MultipartFile file);

    /**
     * 上传土石方量xls解析
     */
    List<EarthworkVolumeItemDTO> uploadEarthworkXls(MultipartFile file);

}
