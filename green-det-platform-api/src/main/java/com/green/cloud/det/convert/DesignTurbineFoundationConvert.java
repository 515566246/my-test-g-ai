package com.green.cloud.det.convert;

import com.green.cloud.det.api.dto.req.DesignTurbineFoundationMainCreateReqDTO;
import com.green.cloud.det.api.dto.req.DesignTurbineFoundationMainUpdateReqDTO;
import com.green.cloud.det.api.dto.req.DesignTurbineFoundationTypeCreateReqDTO;
import com.green.cloud.det.api.dto.req.DesignTurbineFoundationTypeUpdateReqDTO;
import com.green.cloud.det.api.dto.resp.DesignTurbineFoundationMainRespDTO;
import com.green.cloud.det.api.dto.resp.DesignTurbineFoundationTypeRespDTO;
import com.green.cloud.det.entity.DesignTurbineFoundationMainEntity;
import com.green.cloud.det.entity.DesignTurbineFoundationTypeEntity;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 风机基础设计转换器
 */
@Mapper
public interface DesignTurbineFoundationConvert {

    DesignTurbineFoundationConvert INSTANCE = Mappers.getMapper(DesignTurbineFoundationConvert.class);

    // ========== 风机基础主表 ==========

    DesignTurbineFoundationMainEntity convert(DesignTurbineFoundationMainCreateReqDTO createReqDTO);

    DesignTurbineFoundationMainEntity convert(DesignTurbineFoundationMainUpdateReqDTO updateReqDTO);

    DesignTurbineFoundationMainRespDTO convert(DesignTurbineFoundationMainEntity entity);

    List<DesignTurbineFoundationMainRespDTO> convertTurbineFoundationMainList(List<DesignTurbineFoundationMainEntity> list);

    // ========== 风机基础类型 ==========

    DesignTurbineFoundationTypeEntity convert(DesignTurbineFoundationTypeCreateReqDTO createReqDTO);

    DesignTurbineFoundationTypeEntity convert(DesignTurbineFoundationTypeUpdateReqDTO updateReqDTO);

    DesignTurbineFoundationTypeRespDTO convert(DesignTurbineFoundationTypeEntity entity);

    List<DesignTurbineFoundationTypeRespDTO> convertTurbineFoundationTypeList(List<DesignTurbineFoundationTypeEntity> list);

}
