package com.green.cloud.det.convert;

import com.green.cloud.det.api.dto.req.ProjectFileCreateReqDTO;
import com.green.cloud.det.api.dto.resp.ProjectFileRespDTO;
import com.green.cloud.det.entity.ProjectFileEntity;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-05-29T18:04:59+0800",
    comments = "version: 1.5.3.Final, compiler: javac, environment: Java 17.0.12 (Oracle Corporation)"
)
public class ProjectFileConvertImpl implements ProjectFileConvert {

    @Override
    public ProjectFileEntity convert(ProjectFileCreateReqDTO createReqDTO) {
        if ( createReqDTO == null ) {
            return null;
        }

        ProjectFileEntity projectFileEntity = new ProjectFileEntity();

        projectFileEntity.setProjectId( createReqDTO.getProjectId() );
        projectFileEntity.setFilePath( createReqDTO.getFilePath() );
        projectFileEntity.setFileSuffix( createReqDTO.getFileSuffix() );
        projectFileEntity.setFileName( createReqDTO.getFileName() );
        projectFileEntity.setFileType( createReqDTO.getFileType() );

        return projectFileEntity;
    }

    @Override
    public ProjectFileRespDTO convert(ProjectFileEntity entity) {
        if ( entity == null ) {
            return null;
        }

        ProjectFileRespDTO projectFileRespDTO = new ProjectFileRespDTO();

        projectFileRespDTO.setId( entity.getId() );
        projectFileRespDTO.setProjectId( entity.getProjectId() );
        projectFileRespDTO.setFilePath( entity.getFilePath() );
        projectFileRespDTO.setFileSuffix( entity.getFileSuffix() );
        projectFileRespDTO.setFileName( entity.getFileName() );
        projectFileRespDTO.setFileType( entity.getFileType() );
        projectFileRespDTO.setCreateTime( entity.getCreateTime() );
        projectFileRespDTO.setUpdateTime( entity.getUpdateTime() );

        return projectFileRespDTO;
    }

    @Override
    public List<ProjectFileRespDTO> convertList(List<ProjectFileEntity> list) {
        if ( list == null ) {
            return null;
        }

        List<ProjectFileRespDTO> list1 = new ArrayList<ProjectFileRespDTO>( list.size() );
        for ( ProjectFileEntity projectFileEntity : list ) {
            list1.add( convert( projectFileEntity ) );
        }

        return list1;
    }
}
