package com.green.cloud.det.convert;

import com.green.cloud.det.api.dto.req.DesignHoistPlatformCreateReqDTO;
import com.green.cloud.det.api.dto.req.DesignHoistPlatformUpdateReqDTO;
import com.green.cloud.det.api.dto.resp.DesignHoistPlatformRespDTO;
import com.green.cloud.det.entity.DesignHoistPlatformEntity;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 吊装平台转换器
 */
@Mapper
public interface DesignHoistPlatformConvert {

    DesignHoistPlatformConvert INSTANCE = Mappers.getMapper(DesignHoistPlatformConvert.class);

    /**
     * 创建请求转实体
     */
    DesignHoistPlatformEntity convert(DesignHoistPlatformCreateReqDTO createReqDTO);

    /**
     * 更新请求转实体
     */
    DesignHoistPlatformEntity convert(DesignHoistPlatformUpdateReqDTO updateReqDTO);

    /**
     * 实体转响应
     */
    DesignHoistPlatformRespDTO convert(DesignHoistPlatformEntity entity);

    /**
     * 实体列表转响应列表
     */
    List<DesignHoistPlatformRespDTO> convertList(List<DesignHoistPlatformEntity> list);

}
