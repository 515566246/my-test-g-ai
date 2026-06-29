package com.green.cloud.det.convert;

import com.green.cloud.det.api.dto.req.CommonFileDTO;
import com.green.cloud.det.api.dto.req.DesignHoistPlatformCreateReqDTO;
import com.green.cloud.det.api.dto.req.DesignHoistPlatformUpdateReqDTO;
import com.green.cloud.det.api.dto.req.EarthworkVolumeItemDTO;
import com.green.cloud.det.api.dto.resp.DesignHoistPlatformRespDTO;
import com.green.cloud.det.entity.DesignHoistPlatformEntity;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-05-29T18:04:59+0800",
    comments = "version: 1.5.3.Final, compiler: javac, environment: Java 17.0.12 (Oracle Corporation)"
)
public class DesignHoistPlatformConvertImpl implements DesignHoistPlatformConvert {

    @Override
    public DesignHoistPlatformEntity convert(DesignHoistPlatformCreateReqDTO createReqDTO) {
        if ( createReqDTO == null ) {
            return null;
        }

        DesignHoistPlatformEntity designHoistPlatformEntity = new DesignHoistPlatformEntity();

        designHoistPlatformEntity.setProjectId( createReqDTO.getProjectId() );
        designHoistPlatformEntity.setSoilCondition( createReqDTO.getSoilCondition() );
        designHoistPlatformEntity.setHoistRange( createReqDTO.getHoistRange() );
        List<EarthworkVolumeItemDTO> list = createReqDTO.getEarthworkVolumeStr();
        if ( list != null ) {
            designHoistPlatformEntity.setEarthworkVolumeStr( new ArrayList<EarthworkVolumeItemDTO>( list ) );
        }
        List<CommonFileDTO> list1 = createReqDTO.getHoistFiles();
        if ( list1 != null ) {
            designHoistPlatformEntity.setHoistFiles( new ArrayList<CommonFileDTO>( list1 ) );
        }

        return designHoistPlatformEntity;
    }

    @Override
    public DesignHoistPlatformEntity convert(DesignHoistPlatformUpdateReqDTO updateReqDTO) {
        if ( updateReqDTO == null ) {
            return null;
        }

        DesignHoistPlatformEntity designHoistPlatformEntity = new DesignHoistPlatformEntity();

        designHoistPlatformEntity.setId( updateReqDTO.getId() );
        designHoistPlatformEntity.setSoilCondition( updateReqDTO.getSoilCondition() );
        designHoistPlatformEntity.setHoistRange( updateReqDTO.getHoistRange() );
        List<EarthworkVolumeItemDTO> list = updateReqDTO.getEarthworkVolumeStr();
        if ( list != null ) {
            designHoistPlatformEntity.setEarthworkVolumeStr( new ArrayList<EarthworkVolumeItemDTO>( list ) );
        }
        List<CommonFileDTO> list1 = updateReqDTO.getHoistFiles();
        if ( list1 != null ) {
            designHoistPlatformEntity.setHoistFiles( new ArrayList<CommonFileDTO>( list1 ) );
        }

        return designHoistPlatformEntity;
    }

    @Override
    public DesignHoistPlatformRespDTO convert(DesignHoistPlatformEntity entity) {
        if ( entity == null ) {
            return null;
        }

        DesignHoistPlatformRespDTO designHoistPlatformRespDTO = new DesignHoistPlatformRespDTO();

        designHoistPlatformRespDTO.setId( entity.getId() );
        designHoistPlatformRespDTO.setProjectId( entity.getProjectId() );
        designHoistPlatformRespDTO.setSoilCondition( entity.getSoilCondition() );
        designHoistPlatformRespDTO.setHoistRange( entity.getHoistRange() );
        List<EarthworkVolumeItemDTO> list = entity.getEarthworkVolumeStr();
        if ( list != null ) {
            designHoistPlatformRespDTO.setEarthworkVolumeStr( new ArrayList<EarthworkVolumeItemDTO>( list ) );
        }
        List<CommonFileDTO> list1 = entity.getHoistFiles();
        if ( list1 != null ) {
            designHoistPlatformRespDTO.setHoistFiles( new ArrayList<CommonFileDTO>( list1 ) );
        }
        designHoistPlatformRespDTO.setCreateTime( entity.getCreateTime() );
        designHoistPlatformRespDTO.setUpdateTime( entity.getUpdateTime() );

        return designHoistPlatformRespDTO;
    }

    @Override
    public List<DesignHoistPlatformRespDTO> convertList(List<DesignHoistPlatformEntity> list) {
        if ( list == null ) {
            return null;
        }

        List<DesignHoistPlatformRespDTO> list1 = new ArrayList<DesignHoistPlatformRespDTO>( list.size() );
        for ( DesignHoistPlatformEntity designHoistPlatformEntity : list ) {
            list1.add( convert( designHoistPlatformEntity ) );
        }

        return list1;
    }
}
