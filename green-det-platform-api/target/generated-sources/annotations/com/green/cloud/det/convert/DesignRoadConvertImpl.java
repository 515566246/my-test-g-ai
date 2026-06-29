package com.green.cloud.det.convert;

import com.green.cloud.det.api.dto.req.CommonFileDTO;
import com.green.cloud.det.api.dto.req.ConstructionSequenceDTO;
import com.green.cloud.det.api.dto.req.DesignRoadMainCreateReqDTO;
import com.green.cloud.det.api.dto.req.DesignRoadMainUpdateReqDTO;
import com.green.cloud.det.api.dto.req.DesignRoadTypeCreateReqDTO;
import com.green.cloud.det.api.dto.req.DesignRoadTypeUpdateReqDTO;
import com.green.cloud.det.api.dto.req.EarthworkVolumeItemDTO;
import com.green.cloud.det.api.dto.req.RoadProfileElevationImportDTO;
import com.green.cloud.det.api.dto.resp.DesignRoadMainRespDTO;
import com.green.cloud.det.api.dto.resp.DesignRoadTypeRespDTO;
import com.green.cloud.det.entity.DesignRoadMainEntity;
import com.green.cloud.det.entity.DesignRoadTypeEntity;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-05-29T18:04:58+0800",
    comments = "version: 1.5.3.Final, compiler: javac, environment: Java 17.0.12 (Oracle Corporation)"
)
public class DesignRoadConvertImpl implements DesignRoadConvert {

    @Override
    public DesignRoadMainEntity convert(DesignRoadMainCreateReqDTO createReqDTO) {
        if ( createReqDTO == null ) {
            return null;
        }

        DesignRoadMainEntity designRoadMainEntity = new DesignRoadMainEntity();

        designRoadMainEntity.setProjectId( createReqDTO.getProjectId() );
        List<CommonFileDTO> list = createReqDTO.getConstructionFiles();
        if ( list != null ) {
            designRoadMainEntity.setConstructionFiles( new ArrayList<CommonFileDTO>( list ) );
        }

        return designRoadMainEntity;
    }

    @Override
    public DesignRoadMainEntity convert(DesignRoadMainUpdateReqDTO updateReqDTO) {
        if ( updateReqDTO == null ) {
            return null;
        }

        DesignRoadMainEntity designRoadMainEntity = new DesignRoadMainEntity();

        designRoadMainEntity.setId( updateReqDTO.getId() );
        List<CommonFileDTO> list = updateReqDTO.getConstructionFiles();
        if ( list != null ) {
            designRoadMainEntity.setConstructionFiles( new ArrayList<CommonFileDTO>( list ) );
        }

        return designRoadMainEntity;
    }

    @Override
    public DesignRoadMainRespDTO convert(DesignRoadMainEntity entity) {
        if ( entity == null ) {
            return null;
        }

        DesignRoadMainRespDTO designRoadMainRespDTO = new DesignRoadMainRespDTO();

        designRoadMainRespDTO.setId( entity.getId() );
        designRoadMainRespDTO.setProjectId( entity.getProjectId() );
        List<CommonFileDTO> list = entity.getConstructionFiles();
        if ( list != null ) {
            designRoadMainRespDTO.setConstructionFiles( new ArrayList<CommonFileDTO>( list ) );
        }
        designRoadMainRespDTO.setCreateTime( entity.getCreateTime() );
        designRoadMainRespDTO.setUpdateTime( entity.getUpdateTime() );

        return designRoadMainRespDTO;
    }

    @Override
    public List<DesignRoadMainRespDTO> convertRoadMainList(List<DesignRoadMainEntity> list) {
        if ( list == null ) {
            return null;
        }

        List<DesignRoadMainRespDTO> list1 = new ArrayList<DesignRoadMainRespDTO>( list.size() );
        for ( DesignRoadMainEntity designRoadMainEntity : list ) {
            list1.add( convert( designRoadMainEntity ) );
        }

        return list1;
    }

    @Override
    public DesignRoadTypeEntity convert(DesignRoadTypeCreateReqDTO createReqDTO) {
        if ( createReqDTO == null ) {
            return null;
        }

        DesignRoadTypeEntity designRoadTypeEntity = new DesignRoadTypeEntity();

        designRoadTypeEntity.setRoadType( createReqDTO.getRoadType() );
        designRoadTypeEntity.setDesignRoadMainId( createReqDTO.getDesignRoadMainId() );
        designRoadTypeEntity.setRoadWidth( createReqDTO.getRoadWidth() );
        designRoadTypeEntity.setBaseWidth( createReqDTO.getBaseWidth() );
        designRoadTypeEntity.setRoadCenterLine( createReqDTO.getRoadCenterLine() );
        List<RoadProfileElevationImportDTO> list = createReqDTO.getVerticalElevationStr();
        if ( list != null ) {
            designRoadTypeEntity.setVerticalElevationStr( new ArrayList<RoadProfileElevationImportDTO>( list ) );
        }
        designRoadTypeEntity.setMaintenanceRoadWidth( createReqDTO.getMaintenanceRoadWidth() );
        List<CommonFileDTO> list1 = createReqDTO.getRoadFiles();
        if ( list1 != null ) {
            designRoadTypeEntity.setRoadFiles( new ArrayList<CommonFileDTO>( list1 ) );
        }
        List<ConstructionSequenceDTO> list2 = createReqDTO.getConstructionSequence();
        if ( list2 != null ) {
            designRoadTypeEntity.setConstructionSequence( new ArrayList<ConstructionSequenceDTO>( list2 ) );
        }
        List<EarthworkVolumeItemDTO> list3 = createReqDTO.getEarthworkVolumeStr();
        if ( list3 != null ) {
            designRoadTypeEntity.setEarthworkVolumeStr( new ArrayList<EarthworkVolumeItemDTO>( list3 ) );
        }

        return designRoadTypeEntity;
    }

    @Override
    public DesignRoadTypeEntity convert(DesignRoadTypeUpdateReqDTO updateReqDTO) {
        if ( updateReqDTO == null ) {
            return null;
        }

        DesignRoadTypeEntity designRoadTypeEntity = new DesignRoadTypeEntity();

        designRoadTypeEntity.setId( updateReqDTO.getId() );
        designRoadTypeEntity.setRoadType( updateReqDTO.getRoadType() );
        designRoadTypeEntity.setRoadWidth( updateReqDTO.getRoadWidth() );
        designRoadTypeEntity.setBaseWidth( updateReqDTO.getBaseWidth() );
        designRoadTypeEntity.setRoadCenterLine( updateReqDTO.getRoadCenterLine() );
        List<RoadProfileElevationImportDTO> list = updateReqDTO.getVerticalElevationStr();
        if ( list != null ) {
            designRoadTypeEntity.setVerticalElevationStr( new ArrayList<RoadProfileElevationImportDTO>( list ) );
        }
        designRoadTypeEntity.setMaintenanceRoadWidth( updateReqDTO.getMaintenanceRoadWidth() );
        List<CommonFileDTO> list1 = updateReqDTO.getRoadFiles();
        if ( list1 != null ) {
            designRoadTypeEntity.setRoadFiles( new ArrayList<CommonFileDTO>( list1 ) );
        }
        List<ConstructionSequenceDTO> list2 = updateReqDTO.getConstructionSequence();
        if ( list2 != null ) {
            designRoadTypeEntity.setConstructionSequence( new ArrayList<ConstructionSequenceDTO>( list2 ) );
        }
        List<EarthworkVolumeItemDTO> list3 = updateReqDTO.getEarthworkVolumeStr();
        if ( list3 != null ) {
            designRoadTypeEntity.setEarthworkVolumeStr( new ArrayList<EarthworkVolumeItemDTO>( list3 ) );
        }

        return designRoadTypeEntity;
    }

    @Override
    public DesignRoadTypeRespDTO convert(DesignRoadTypeEntity entity) {
        if ( entity == null ) {
            return null;
        }

        DesignRoadTypeRespDTO designRoadTypeRespDTO = new DesignRoadTypeRespDTO();

        designRoadTypeRespDTO.setId( entity.getId() );
        designRoadTypeRespDTO.setRoadType( entity.getRoadType() );
        designRoadTypeRespDTO.setDesignRoadMainId( entity.getDesignRoadMainId() );
        designRoadTypeRespDTO.setRoadWidth( entity.getRoadWidth() );
        designRoadTypeRespDTO.setBaseWidth( entity.getBaseWidth() );
        designRoadTypeRespDTO.setRoadLength( entity.getRoadLength() );
        designRoadTypeRespDTO.setRoadCenterLine( entity.getRoadCenterLine() );
        List<RoadProfileElevationImportDTO> list = entity.getVerticalElevationStr();
        if ( list != null ) {
            designRoadTypeRespDTO.setVerticalElevationStr( new ArrayList<RoadProfileElevationImportDTO>( list ) );
        }
        designRoadTypeRespDTO.setMaintenanceRoadWidth( entity.getMaintenanceRoadWidth() );
        List<CommonFileDTO> list1 = entity.getRoadFiles();
        if ( list1 != null ) {
            designRoadTypeRespDTO.setRoadFiles( new ArrayList<CommonFileDTO>( list1 ) );
        }
        List<ConstructionSequenceDTO> list2 = entity.getConstructionSequence();
        if ( list2 != null ) {
            designRoadTypeRespDTO.setConstructionSequence( new ArrayList<ConstructionSequenceDTO>( list2 ) );
        }
        List<EarthworkVolumeItemDTO> list3 = entity.getEarthworkVolumeStr();
        if ( list3 != null ) {
            designRoadTypeRespDTO.setEarthworkVolumeStr( new ArrayList<EarthworkVolumeItemDTO>( list3 ) );
        }
        designRoadTypeRespDTO.setCreateTime( entity.getCreateTime() );
        designRoadTypeRespDTO.setUpdateTime( entity.getUpdateTime() );

        return designRoadTypeRespDTO;
    }

    @Override
    public List<DesignRoadTypeRespDTO> convertRoadTypeList(List<DesignRoadTypeEntity> list) {
        if ( list == null ) {
            return null;
        }

        List<DesignRoadTypeRespDTO> list1 = new ArrayList<DesignRoadTypeRespDTO>( list.size() );
        for ( DesignRoadTypeEntity designRoadTypeEntity : list ) {
            list1.add( convert( designRoadTypeEntity ) );
        }

        return list1;
    }
}
