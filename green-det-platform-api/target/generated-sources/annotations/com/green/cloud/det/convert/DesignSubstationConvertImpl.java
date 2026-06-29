package com.green.cloud.det.convert;

import com.green.cloud.det.api.dto.req.CommonFileDTO;
import com.green.cloud.det.api.dto.req.ConstructionSequenceDTO;
import com.green.cloud.det.api.dto.req.DesignSubstationMainCreateReqDTO;
import com.green.cloud.det.api.dto.req.DesignSubstationMainUpdateReqDTO;
import com.green.cloud.det.api.dto.req.DesignSubstationTypeCreateReqDTO;
import com.green.cloud.det.api.dto.req.DesignSubstationTypeUpdateReqDTO;
import com.green.cloud.det.api.dto.req.EarthworkVolumeItemDTO;
import com.green.cloud.det.api.dto.req.RoadProfileElevationImportDTO;
import com.green.cloud.det.api.dto.resp.DesignSubstationMainRespDTO;
import com.green.cloud.det.api.dto.resp.DesignSubstationTypeRespDTO;
import com.green.cloud.det.entity.DesignSubstationMainEntity;
import com.green.cloud.det.entity.DesignSubstationTypeEntity;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-05-29T18:04:59+0800",
    comments = "version: 1.5.3.Final, compiler: javac, environment: Java 17.0.12 (Oracle Corporation)"
)
public class DesignSubstationConvertImpl implements DesignSubstationConvert {

    @Override
    public DesignSubstationMainEntity convert(DesignSubstationMainCreateReqDTO createReqDTO) {
        if ( createReqDTO == null ) {
            return null;
        }

        DesignSubstationMainEntity designSubstationMainEntity = new DesignSubstationMainEntity();

        designSubstationMainEntity.setProjectId( createReqDTO.getProjectId() );
        List<CommonFileDTO> list = createReqDTO.getConstructionFiles();
        if ( list != null ) {
            designSubstationMainEntity.setConstructionFiles( new ArrayList<CommonFileDTO>( list ) );
        }

        return designSubstationMainEntity;
    }

    @Override
    public DesignSubstationMainEntity convert(DesignSubstationMainUpdateReqDTO updateReqDTO) {
        if ( updateReqDTO == null ) {
            return null;
        }

        DesignSubstationMainEntity designSubstationMainEntity = new DesignSubstationMainEntity();

        designSubstationMainEntity.setId( updateReqDTO.getId() );
        List<CommonFileDTO> list = updateReqDTO.getConstructionFiles();
        if ( list != null ) {
            designSubstationMainEntity.setConstructionFiles( new ArrayList<CommonFileDTO>( list ) );
        }

        return designSubstationMainEntity;
    }

    @Override
    public DesignSubstationMainRespDTO convert(DesignSubstationMainEntity entity) {
        if ( entity == null ) {
            return null;
        }

        DesignSubstationMainRespDTO designSubstationMainRespDTO = new DesignSubstationMainRespDTO();

        designSubstationMainRespDTO.setId( entity.getId() );
        designSubstationMainRespDTO.setProjectId( entity.getProjectId() );
        List<CommonFileDTO> list = entity.getConstructionFiles();
        if ( list != null ) {
            designSubstationMainRespDTO.setConstructionFiles( new ArrayList<CommonFileDTO>( list ) );
        }
        designSubstationMainRespDTO.setCreateTime( entity.getCreateTime() );
        designSubstationMainRespDTO.setUpdateTime( entity.getUpdateTime() );

        return designSubstationMainRespDTO;
    }

    @Override
    public List<DesignSubstationMainRespDTO> convertSubstationMainList(List<DesignSubstationMainEntity> list) {
        if ( list == null ) {
            return null;
        }

        List<DesignSubstationMainRespDTO> list1 = new ArrayList<DesignSubstationMainRespDTO>( list.size() );
        for ( DesignSubstationMainEntity designSubstationMainEntity : list ) {
            list1.add( convert( designSubstationMainEntity ) );
        }

        return list1;
    }

    @Override
    public DesignSubstationTypeEntity convert(DesignSubstationTypeCreateReqDTO createReqDTO) {
        if ( createReqDTO == null ) {
            return null;
        }

        DesignSubstationTypeEntity designSubstationTypeEntity = new DesignSubstationTypeEntity();

        designSubstationTypeEntity.setDesignSubstationMainId( createReqDTO.getDesignSubstationMainId() );
        designSubstationTypeEntity.setSubstationRelaType( createReqDTO.getSubstationRelaType() );
        designSubstationTypeEntity.setBuildingMainHeight( createReqDTO.getBuildingMainHeight() );
        designSubstationTypeEntity.setBuildingMainRange( createReqDTO.getBuildingMainRange() );
        designSubstationTypeEntity.setEarthworkCondition( createReqDTO.getEarthworkCondition() );
        designSubstationTypeEntity.setRoadWidth( createReqDTO.getRoadWidth() );
        designSubstationTypeEntity.setBaseWidth( createReqDTO.getBaseWidth() );
        designSubstationTypeEntity.setRoadCenterLine( createReqDTO.getRoadCenterLine() );
        List<RoadProfileElevationImportDTO> list = createReqDTO.getVerticalElevationStr();
        if ( list != null ) {
            designSubstationTypeEntity.setVerticalElevationStr( new ArrayList<RoadProfileElevationImportDTO>( list ) );
        }
        List<EarthworkVolumeItemDTO> list1 = createReqDTO.getEarthworkVolumeStr();
        if ( list1 != null ) {
            designSubstationTypeEntity.setEarthworkVolumeStr( new ArrayList<EarthworkVolumeItemDTO>( list1 ) );
        }
        List<ConstructionSequenceDTO> list2 = createReqDTO.getConstructionSequence();
        if ( list2 != null ) {
            designSubstationTypeEntity.setConstructionSequence( new ArrayList<ConstructionSequenceDTO>( list2 ) );
        }
        List<CommonFileDTO> list3 = createReqDTO.getConstructionFiles();
        if ( list3 != null ) {
            designSubstationTypeEntity.setConstructionFiles( new ArrayList<CommonFileDTO>( list3 ) );
        }

        return designSubstationTypeEntity;
    }

    @Override
    public DesignSubstationTypeEntity convert(DesignSubstationTypeUpdateReqDTO updateReqDTO) {
        if ( updateReqDTO == null ) {
            return null;
        }

        DesignSubstationTypeEntity designSubstationTypeEntity = new DesignSubstationTypeEntity();

        designSubstationTypeEntity.setId( updateReqDTO.getId() );
        designSubstationTypeEntity.setSubstationRelaType( updateReqDTO.getSubstationRelaType() );
        designSubstationTypeEntity.setBuildingMainHeight( updateReqDTO.getBuildingMainHeight() );
        designSubstationTypeEntity.setBuildingMainRange( updateReqDTO.getBuildingMainRange() );
        designSubstationTypeEntity.setEarthworkCondition( updateReqDTO.getEarthworkCondition() );
        designSubstationTypeEntity.setRoadWidth( updateReqDTO.getRoadWidth() );
        designSubstationTypeEntity.setBaseWidth( updateReqDTO.getBaseWidth() );
        designSubstationTypeEntity.setRoadCenterLine( updateReqDTO.getRoadCenterLine() );
        List<RoadProfileElevationImportDTO> list = updateReqDTO.getVerticalElevationStr();
        if ( list != null ) {
            designSubstationTypeEntity.setVerticalElevationStr( new ArrayList<RoadProfileElevationImportDTO>( list ) );
        }
        List<EarthworkVolumeItemDTO> list1 = updateReqDTO.getEarthworkVolumeStr();
        if ( list1 != null ) {
            designSubstationTypeEntity.setEarthworkVolumeStr( new ArrayList<EarthworkVolumeItemDTO>( list1 ) );
        }
        List<ConstructionSequenceDTO> list2 = updateReqDTO.getConstructionSequence();
        if ( list2 != null ) {
            designSubstationTypeEntity.setConstructionSequence( new ArrayList<ConstructionSequenceDTO>( list2 ) );
        }
        List<CommonFileDTO> list3 = updateReqDTO.getConstructionFiles();
        if ( list3 != null ) {
            designSubstationTypeEntity.setConstructionFiles( new ArrayList<CommonFileDTO>( list3 ) );
        }

        return designSubstationTypeEntity;
    }

    @Override
    public DesignSubstationTypeRespDTO convert(DesignSubstationTypeEntity entity) {
        if ( entity == null ) {
            return null;
        }

        DesignSubstationTypeRespDTO designSubstationTypeRespDTO = new DesignSubstationTypeRespDTO();

        designSubstationTypeRespDTO.setId( entity.getId() );
        designSubstationTypeRespDTO.setDesignSubstationMainId( entity.getDesignSubstationMainId() );
        designSubstationTypeRespDTO.setSubstationRelaType( entity.getSubstationRelaType() );
        designSubstationTypeRespDTO.setBuildingMainHeight( entity.getBuildingMainHeight() );
        designSubstationTypeRespDTO.setBuildingMainRange( entity.getBuildingMainRange() );
        designSubstationTypeRespDTO.setEarthworkCondition( entity.getEarthworkCondition() );
        designSubstationTypeRespDTO.setRoadWidth( entity.getRoadWidth() );
        designSubstationTypeRespDTO.setBaseWidth( entity.getBaseWidth() );
        designSubstationTypeRespDTO.setRoadCenterLine( entity.getRoadCenterLine() );
        List<RoadProfileElevationImportDTO> list = entity.getVerticalElevationStr();
        if ( list != null ) {
            designSubstationTypeRespDTO.setVerticalElevationStr( new ArrayList<RoadProfileElevationImportDTO>( list ) );
        }
        List<EarthworkVolumeItemDTO> list1 = entity.getEarthworkVolumeStr();
        if ( list1 != null ) {
            designSubstationTypeRespDTO.setEarthworkVolumeStr( new ArrayList<EarthworkVolumeItemDTO>( list1 ) );
        }
        List<ConstructionSequenceDTO> list2 = entity.getConstructionSequence();
        if ( list2 != null ) {
            designSubstationTypeRespDTO.setConstructionSequence( new ArrayList<ConstructionSequenceDTO>( list2 ) );
        }
        List<CommonFileDTO> list3 = entity.getConstructionFiles();
        if ( list3 != null ) {
            designSubstationTypeRespDTO.setConstructionFiles( new ArrayList<CommonFileDTO>( list3 ) );
        }
        designSubstationTypeRespDTO.setCreateTime( entity.getCreateTime() );
        designSubstationTypeRespDTO.setUpdateTime( entity.getUpdateTime() );

        return designSubstationTypeRespDTO;
    }

    @Override
    public List<DesignSubstationTypeRespDTO> convertSubstationTypeList(List<DesignSubstationTypeEntity> list) {
        if ( list == null ) {
            return null;
        }

        List<DesignSubstationTypeRespDTO> list1 = new ArrayList<DesignSubstationTypeRespDTO>( list.size() );
        for ( DesignSubstationTypeEntity designSubstationTypeEntity : list ) {
            list1.add( convert( designSubstationTypeEntity ) );
        }

        return list1;
    }
}
