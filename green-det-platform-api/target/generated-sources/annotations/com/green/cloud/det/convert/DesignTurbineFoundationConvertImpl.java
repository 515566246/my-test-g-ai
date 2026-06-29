package com.green.cloud.det.convert;

import com.green.cloud.det.api.dto.req.CommonFileDTO;
import com.green.cloud.det.api.dto.req.ConstructionSequenceDTO;
import com.green.cloud.det.api.dto.req.DesignTurbineFoundationMainCreateReqDTO;
import com.green.cloud.det.api.dto.req.DesignTurbineFoundationMainUpdateReqDTO;
import com.green.cloud.det.api.dto.req.DesignTurbineFoundationTypeCreateReqDTO;
import com.green.cloud.det.api.dto.req.DesignTurbineFoundationTypeUpdateReqDTO;
import com.green.cloud.det.api.dto.req.EarthworkVolumeItemDTO;
import com.green.cloud.det.api.dto.resp.DesignTurbineFoundationMainRespDTO;
import com.green.cloud.det.api.dto.resp.DesignTurbineFoundationTypeRespDTO;
import com.green.cloud.det.entity.DesignTurbineFoundationMainEntity;
import com.green.cloud.det.entity.DesignTurbineFoundationTypeEntity;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-05-29T18:04:59+0800",
    comments = "version: 1.5.3.Final, compiler: javac, environment: Java 17.0.12 (Oracle Corporation)"
)
public class DesignTurbineFoundationConvertImpl implements DesignTurbineFoundationConvert {

    @Override
    public DesignTurbineFoundationMainEntity convert(DesignTurbineFoundationMainCreateReqDTO createReqDTO) {
        if ( createReqDTO == null ) {
            return null;
        }

        DesignTurbineFoundationMainEntity designTurbineFoundationMainEntity = new DesignTurbineFoundationMainEntity();

        designTurbineFoundationMainEntity.setProjectId( createReqDTO.getProjectId() );
        designTurbineFoundationMainEntity.setConstructionFiles( createReqDTO.getConstructionFiles() );

        return designTurbineFoundationMainEntity;
    }

    @Override
    public DesignTurbineFoundationMainEntity convert(DesignTurbineFoundationMainUpdateReqDTO updateReqDTO) {
        if ( updateReqDTO == null ) {
            return null;
        }

        DesignTurbineFoundationMainEntity designTurbineFoundationMainEntity = new DesignTurbineFoundationMainEntity();

        designTurbineFoundationMainEntity.setId( updateReqDTO.getId() );
        designTurbineFoundationMainEntity.setConstructionFiles( updateReqDTO.getConstructionFiles() );

        return designTurbineFoundationMainEntity;
    }

    @Override
    public DesignTurbineFoundationMainRespDTO convert(DesignTurbineFoundationMainEntity entity) {
        if ( entity == null ) {
            return null;
        }

        DesignTurbineFoundationMainRespDTO designTurbineFoundationMainRespDTO = new DesignTurbineFoundationMainRespDTO();

        designTurbineFoundationMainRespDTO.setId( entity.getId() );
        designTurbineFoundationMainRespDTO.setProjectId( entity.getProjectId() );
        designTurbineFoundationMainRespDTO.setConstructionFiles( entity.getConstructionFiles() );
        designTurbineFoundationMainRespDTO.setCreateTime( entity.getCreateTime() );
        designTurbineFoundationMainRespDTO.setUpdateTime( entity.getUpdateTime() );

        return designTurbineFoundationMainRespDTO;
    }

    @Override
    public List<DesignTurbineFoundationMainRespDTO> convertTurbineFoundationMainList(List<DesignTurbineFoundationMainEntity> list) {
        if ( list == null ) {
            return null;
        }

        List<DesignTurbineFoundationMainRespDTO> list1 = new ArrayList<DesignTurbineFoundationMainRespDTO>( list.size() );
        for ( DesignTurbineFoundationMainEntity designTurbineFoundationMainEntity : list ) {
            list1.add( convert( designTurbineFoundationMainEntity ) );
        }

        return list1;
    }

    @Override
    public DesignTurbineFoundationTypeEntity convert(DesignTurbineFoundationTypeCreateReqDTO createReqDTO) {
        if ( createReqDTO == null ) {
            return null;
        }

        DesignTurbineFoundationTypeEntity designTurbineFoundationTypeEntity = new DesignTurbineFoundationTypeEntity();

        designTurbineFoundationTypeEntity.setSchemeName( createReqDTO.getSchemeName() );
        designTurbineFoundationTypeEntity.setSchemeOrder( createReqDTO.getSchemeOrder() );
        designTurbineFoundationTypeEntity.setKeyData( createReqDTO.getKeyData() );
        List<EarthworkVolumeItemDTO> list = createReqDTO.getEarthworkVolumeStr();
        if ( list != null ) {
            designTurbineFoundationTypeEntity.setEarthworkVolumeStr( new ArrayList<EarthworkVolumeItemDTO>( list ) );
        }
        designTurbineFoundationTypeEntity.setSoilCondition( createReqDTO.getSoilCondition() );
        List<CommonFileDTO> list1 = createReqDTO.getTurbineFiles();
        if ( list1 != null ) {
            designTurbineFoundationTypeEntity.setTurbineFiles( new ArrayList<CommonFileDTO>( list1 ) );
        }
        List<ConstructionSequenceDTO> list2 = createReqDTO.getConstructionSequence();
        if ( list2 != null ) {
            designTurbineFoundationTypeEntity.setConstructionSequence( new ArrayList<ConstructionSequenceDTO>( list2 ) );
        }

        return designTurbineFoundationTypeEntity;
    }

    @Override
    public DesignTurbineFoundationTypeEntity convert(DesignTurbineFoundationTypeUpdateReqDTO updateReqDTO) {
        if ( updateReqDTO == null ) {
            return null;
        }

        DesignTurbineFoundationTypeEntity designTurbineFoundationTypeEntity = new DesignTurbineFoundationTypeEntity();

        designTurbineFoundationTypeEntity.setId( updateReqDTO.getId() );
        designTurbineFoundationTypeEntity.setSchemeName( updateReqDTO.getSchemeName() );
        designTurbineFoundationTypeEntity.setSchemeOrder( updateReqDTO.getSchemeOrder() );
        designTurbineFoundationTypeEntity.setKeyData( updateReqDTO.getKeyData() );
        List<EarthworkVolumeItemDTO> list = updateReqDTO.getEarthworkVolumeStr();
        if ( list != null ) {
            designTurbineFoundationTypeEntity.setEarthworkVolumeStr( new ArrayList<EarthworkVolumeItemDTO>( list ) );
        }
        designTurbineFoundationTypeEntity.setSoilCondition( updateReqDTO.getSoilCondition() );
        List<CommonFileDTO> list1 = updateReqDTO.getTurbineFiles();
        if ( list1 != null ) {
            designTurbineFoundationTypeEntity.setTurbineFiles( new ArrayList<CommonFileDTO>( list1 ) );
        }
        List<ConstructionSequenceDTO> list2 = updateReqDTO.getConstructionSequence();
        if ( list2 != null ) {
            designTurbineFoundationTypeEntity.setConstructionSequence( new ArrayList<ConstructionSequenceDTO>( list2 ) );
        }

        return designTurbineFoundationTypeEntity;
    }

    @Override
    public DesignTurbineFoundationTypeRespDTO convert(DesignTurbineFoundationTypeEntity entity) {
        if ( entity == null ) {
            return null;
        }

        DesignTurbineFoundationTypeRespDTO designTurbineFoundationTypeRespDTO = new DesignTurbineFoundationTypeRespDTO();

        designTurbineFoundationTypeRespDTO.setId( entity.getId() );
        designTurbineFoundationTypeRespDTO.setProjectId( entity.getProjectId() );
        designTurbineFoundationTypeRespDTO.setSchemeName( entity.getSchemeName() );
        designTurbineFoundationTypeRespDTO.setSchemeOrder( entity.getSchemeOrder() );
        designTurbineFoundationTypeRespDTO.setKeyData( entity.getKeyData() );
        List<EarthworkVolumeItemDTO> list = entity.getEarthworkVolumeStr();
        if ( list != null ) {
            designTurbineFoundationTypeRespDTO.setEarthworkVolumeStr( new ArrayList<EarthworkVolumeItemDTO>( list ) );
        }
        designTurbineFoundationTypeRespDTO.setSoilCondition( entity.getSoilCondition() );
        List<CommonFileDTO> list1 = entity.getTurbineFiles();
        if ( list1 != null ) {
            designTurbineFoundationTypeRespDTO.setTurbineFiles( new ArrayList<CommonFileDTO>( list1 ) );
        }
        List<ConstructionSequenceDTO> list2 = entity.getConstructionSequence();
        if ( list2 != null ) {
            designTurbineFoundationTypeRespDTO.setConstructionSequence( new ArrayList<ConstructionSequenceDTO>( list2 ) );
        }
        designTurbineFoundationTypeRespDTO.setCreateTime( entity.getCreateTime() );
        designTurbineFoundationTypeRespDTO.setUpdateTime( entity.getUpdateTime() );

        return designTurbineFoundationTypeRespDTO;
    }

    @Override
    public List<DesignTurbineFoundationTypeRespDTO> convertTurbineFoundationTypeList(List<DesignTurbineFoundationTypeEntity> list) {
        if ( list == null ) {
            return null;
        }

        List<DesignTurbineFoundationTypeRespDTO> list1 = new ArrayList<DesignTurbineFoundationTypeRespDTO>( list.size() );
        for ( DesignTurbineFoundationTypeEntity designTurbineFoundationTypeEntity : list ) {
            list1.add( convert( designTurbineFoundationTypeEntity ) );
        }

        return list1;
    }
}
