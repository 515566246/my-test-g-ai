package com.green.cloud.det.convert;

import com.green.cloud.det.api.dto.req.DesignSubstationMainCreateReqDTO;
import com.green.cloud.det.api.dto.req.DesignSubstationMainUpdateReqDTO;
import com.green.cloud.det.api.dto.req.DesignSubstationTypeCreateReqDTO;
import com.green.cloud.det.api.dto.req.DesignSubstationTypeUpdateReqDTO;
import com.green.cloud.det.api.dto.resp.DesignSubstationMainRespDTO;
import com.green.cloud.det.api.dto.resp.DesignSubstationTypeRespDTO;
import com.green.cloud.det.entity.DesignSubstationMainEntity;
import com.green.cloud.det.entity.DesignSubstationTypeEntity;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 升压站设计转换器
 */
@Mapper
public interface DesignSubstationConvert {

    DesignSubstationConvert INSTANCE = Mappers.getMapper(DesignSubstationConvert.class);

    // ========== 升压站主表 ==========

    DesignSubstationMainEntity convert(DesignSubstationMainCreateReqDTO createReqDTO);

    DesignSubstationMainEntity convert(DesignSubstationMainUpdateReqDTO updateReqDTO);

    DesignSubstationMainRespDTO convert(DesignSubstationMainEntity entity);

    List<DesignSubstationMainRespDTO> convertSubstationMainList(List<DesignSubstationMainEntity> list);

    // ========== 升压站类型 ==========

    DesignSubstationTypeEntity convert(DesignSubstationTypeCreateReqDTO createReqDTO);

    DesignSubstationTypeEntity convert(DesignSubstationTypeUpdateReqDTO updateReqDTO);

    DesignSubstationTypeRespDTO convert(DesignSubstationTypeEntity entity);

    List<DesignSubstationTypeRespDTO> convertSubstationTypeList(List<DesignSubstationTypeEntity> list);

}
