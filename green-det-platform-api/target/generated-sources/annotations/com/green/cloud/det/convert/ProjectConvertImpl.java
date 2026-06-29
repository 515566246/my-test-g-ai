package com.green.cloud.det.convert;

import com.green.cloud.det.api.dto.req.ProjectCreateReqDTO;
import com.green.cloud.det.api.dto.req.ProjectUpdateReqDTO;
import com.green.cloud.det.api.dto.resp.ProjectRespDTO;
import com.green.cloud.det.entity.DetProjectPO;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-05-29T18:04:59+0800",
    comments = "version: 1.5.3.Final, compiler: javac, environment: Java 17.0.12 (Oracle Corporation)"
)
public class ProjectConvertImpl implements ProjectConvert {

    @Override
    public DetProjectPO convert(ProjectCreateReqDTO createReqDTO) {
        if ( createReqDTO == null ) {
            return null;
        }

        DetProjectPO detProjectPO = new DetProjectPO();

        detProjectPO.setProjectLocalPath( createReqDTO.getProjectLocalPath() );
        detProjectPO.setProjectName( createReqDTO.getProjectName() );
        detProjectPO.setProvince( createReqDTO.getProvince() );
        detProjectPO.setCity( createReqDTO.getCity() );
        detProjectPO.setDistrict( createReqDTO.getDistrict() );
        detProjectPO.setAddress( createReqDTO.getAddress() );
        detProjectPO.setLongitude( createReqDTO.getLongitude() );
        detProjectPO.setLatitude( createReqDTO.getLatitude() );
        detProjectPO.setStartDate( createReqDTO.getStartDate() );
        detProjectPO.setEndDate( createReqDTO.getEndDate() );
        detProjectPO.setManagerId( createReqDTO.getManagerId() );
        detProjectPO.setManagerName( createReqDTO.getManagerName() );
        detProjectPO.setManagerPhone( createReqDTO.getManagerPhone() );
        detProjectPO.setStatus( createReqDTO.getStatus() );
        detProjectPO.setDescription( createReqDTO.getDescription() );
        detProjectPO.setAreaContent( createReqDTO.getAreaContent() );
        detProjectPO.setFjContent( createReqDTO.getFjContent() );

        return detProjectPO;
    }

    @Override
    public DetProjectPO convert(ProjectUpdateReqDTO updateReqDTO) {
        if ( updateReqDTO == null ) {
            return null;
        }

        DetProjectPO detProjectPO = new DetProjectPO();

        detProjectPO.setId( updateReqDTO.getId() );
        detProjectPO.setProjectLocalPath( updateReqDTO.getProjectLocalPath() );
        detProjectPO.setProjectName( updateReqDTO.getProjectName() );
        detProjectPO.setProvince( updateReqDTO.getProvince() );
        detProjectPO.setCity( updateReqDTO.getCity() );
        detProjectPO.setDistrict( updateReqDTO.getDistrict() );
        detProjectPO.setAddress( updateReqDTO.getAddress() );
        detProjectPO.setLongitude( updateReqDTO.getLongitude() );
        detProjectPO.setLatitude( updateReqDTO.getLatitude() );
        detProjectPO.setStartDate( updateReqDTO.getStartDate() );
        detProjectPO.setEndDate( updateReqDTO.getEndDate() );
        detProjectPO.setManagerId( updateReqDTO.getManagerId() );
        detProjectPO.setManagerName( updateReqDTO.getManagerName() );
        detProjectPO.setManagerPhone( updateReqDTO.getManagerPhone() );
        detProjectPO.setStatus( updateReqDTO.getStatus() );
        detProjectPO.setStatusStartDate( updateReqDTO.getStatusStartDate() );
        detProjectPO.setProgress( updateReqDTO.getProgress() );
        detProjectPO.setDescription( updateReqDTO.getDescription() );
        detProjectPO.setAreaContent( updateReqDTO.getAreaContent() );
        detProjectPO.setFjContent( updateReqDTO.getFjContent() );

        return detProjectPO;
    }

    @Override
    public ProjectRespDTO convert(DetProjectPO entity) {
        if ( entity == null ) {
            return null;
        }

        ProjectRespDTO projectRespDTO = new ProjectRespDTO();

        projectRespDTO.setId( entity.getId() );
        projectRespDTO.setProjectLocalPath( entity.getProjectLocalPath() );
        projectRespDTO.setProjectCode( entity.getProjectCode() );
        projectRespDTO.setProjectName( entity.getProjectName() );
        projectRespDTO.setProvince( entity.getProvince() );
        projectRespDTO.setCity( entity.getCity() );
        projectRespDTO.setDistrict( entity.getDistrict() );
        projectRespDTO.setAddress( entity.getAddress() );
        projectRespDTO.setLongitude( entity.getLongitude() );
        projectRespDTO.setLatitude( entity.getLatitude() );
        projectRespDTO.setStartDate( entity.getStartDate() );
        projectRespDTO.setEndDate( entity.getEndDate() );
        projectRespDTO.setManagerId( entity.getManagerId() );
        projectRespDTO.setManagerName( entity.getManagerName() );
        projectRespDTO.setManagerPhone( entity.getManagerPhone() );
        projectRespDTO.setStatus( entity.getStatus() );
        projectRespDTO.setStatusStartDate( entity.getStatusStartDate() );
        projectRespDTO.setProgress( entity.getProgress() );
        projectRespDTO.setDescription( entity.getDescription() );
        projectRespDTO.setAreaContent( entity.getAreaContent() );
        projectRespDTO.setFjContent( entity.getFjContent() );
        projectRespDTO.setCreateTime( entity.getCreateTime() );
        projectRespDTO.setUpdateTime( entity.getUpdateTime() );

        return projectRespDTO;
    }

    @Override
    public List<ProjectRespDTO> convertList(List<DetProjectPO> list) {
        if ( list == null ) {
            return null;
        }

        List<ProjectRespDTO> list1 = new ArrayList<ProjectRespDTO>( list.size() );
        for ( DetProjectPO detProjectPO : list ) {
            list1.add( convert( detProjectPO ) );
        }

        return list1;
    }
}
