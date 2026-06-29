package com.green.cloud.det.convert;

import com.green.cloud.det.api.dto.req.DesignRoadMainCreateReqDTO;
import com.green.cloud.det.api.dto.req.DesignRoadMainUpdateReqDTO;
import com.green.cloud.det.api.dto.req.DesignRoadTypeCreateReqDTO;
import com.green.cloud.det.api.dto.req.DesignRoadTypeUpdateReqDTO;
import com.green.cloud.det.api.dto.resp.DesignRoadMainRespDTO;
import com.green.cloud.det.api.dto.resp.DesignRoadTypeRespDTO;
import com.green.cloud.det.entity.DesignRoadMainEntity;
import com.green.cloud.det.entity.DesignRoadTypeEntity;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 道路设计转换器
 */
@Mapper
public interface DesignRoadConvert {

    DesignRoadConvert INSTANCE = Mappers.getMapper(DesignRoadConvert.class);

    // ========== 道路主表 ==========

    DesignRoadMainEntity convert(DesignRoadMainCreateReqDTO createReqDTO);

    DesignRoadMainEntity convert(DesignRoadMainUpdateReqDTO updateReqDTO);

    DesignRoadMainRespDTO convert(DesignRoadMainEntity entity);

    List<DesignRoadMainRespDTO> convertRoadMainList(List<DesignRoadMainEntity> list);

    // ========== 道路类型 ==========

    DesignRoadTypeEntity convert(DesignRoadTypeCreateReqDTO createReqDTO);

    DesignRoadTypeEntity convert(DesignRoadTypeUpdateReqDTO updateReqDTO);

    DesignRoadTypeRespDTO convert(DesignRoadTypeEntity entity);

    List<DesignRoadTypeRespDTO> convertRoadTypeList(List<DesignRoadTypeEntity> list);

}
