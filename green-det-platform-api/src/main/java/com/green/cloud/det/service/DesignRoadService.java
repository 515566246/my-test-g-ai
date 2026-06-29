package com.green.cloud.det.service;

import com.green.cloud.det.api.dto.req.DesignRoadCreateReqDTO;
import com.green.cloud.det.api.dto.req.DesignRoadMainCreateReqDTO;
import com.green.cloud.det.api.dto.req.DesignRoadMainUpdateReqDTO;
import com.green.cloud.det.api.dto.req.DesignRoadTypeCreateReqDTO;
import com.green.cloud.det.api.dto.req.DesignRoadTypeUpdateReqDTO;
import com.green.cloud.det.api.dto.req.DesignRoadUpdateReqDTO;
import com.green.cloud.det.api.dto.req.RoadProfileElevationImportDTO;
import com.green.cloud.det.api.dto.resp.DesignRoadMainRespDTO;
import com.green.cloud.det.api.dto.resp.DesignRoadRespDTO;
import com.green.cloud.det.api.dto.resp.DesignRoadTypeRespDTO;
import com.green.cloud.det.api.dto.resp.EarthworkVolumeItemDTO;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

/**
 * 道路设计服务接口
 */
public interface DesignRoadService {

    // ========== 道路设计（主表+子表一起操作） ==========

    /**
     * 创建道路设计（主表+子表一起提交）
     */
    Long createDesignRoad(DesignRoadCreateReqDTO createReqDTO);

    /**
     * 更新道路设计（主表+子表一起提交）
     */
    void updateDesignRoad(DesignRoadUpdateReqDTO updateReqDTO);

    /**
     * 通过项目ID获取道路设计（主表+子表）
     */
    DesignRoadRespDTO getDesignRoadByProjectId(Long projectId);

    /**
     * 上传土石方量xls文件并解析
     */
    List<EarthworkVolumeItemDTO> uploadEarthworkXls(MultipartFile file);

    /**
     * 导入道路纵断高程Excel文件
     */
    List<RoadProfileElevationImportDTO> importRoadProfileElevation(MultipartFile file);

    // ========== 道路主表（内部复用） ==========

    /**
     * 创建道路主表
     */
    Long createDesignRoadMain(DesignRoadMainCreateReqDTO createReqDTO);

    /**
     * 更新道路主表
     */
    void updateDesignRoadMain(DesignRoadMainUpdateReqDTO updateReqDTO);

    /**
     * 删除道路主表
     */
    void deleteDesignRoadMain(Long id);

    /**
     * 获取道路主表
     */
    DesignRoadMainRespDTO getDesignRoadMain(Long id);

    /**
     * 获取项目道路主表
     */
    DesignRoadMainRespDTO getDesignRoadMainByProjectId(Long projectId);

    // ========== 道路类型（内部复用） ==========

    /**
     * 创建道路类型
     */
    Long createDesignRoadType(DesignRoadTypeCreateReqDTO createReqDTO);

    /**
     * 更新道路类型
     */
    void updateDesignRoadType(DesignRoadTypeUpdateReqDTO updateReqDTO);

    /**
     * 删除道路类型
     */
    void deleteDesignRoadType(Long id);

    /**
     * 获取道路类型
     */
    DesignRoadTypeRespDTO getDesignRoadType(Long id);

    /**
     * 获取道路主表下的道路类型列表
     */
    List<DesignRoadTypeRespDTO> getDesignRoadTypeListByMainId(Long designRoadMainId);

    Map<String, String> getDesignRoadByProjectIdAndRoadName(Long roadTypeId, String roadName);
}
