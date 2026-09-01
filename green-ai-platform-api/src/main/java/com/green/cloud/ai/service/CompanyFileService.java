package com.green.cloud.ai.service;

import com.green.cloud.ai.api.dto.req.CompanyFileReqDTO;
import com.green.cloud.ai.api.dto.resp.FileRespDTO;
import com.green.cloud.ai.infrastructure.enums.CompanyFileCategoryEnum;

import java.util.List;

/**
 * 企业文件服务接口
 */
public interface CompanyFileService{

    /**
     * 根据条件查询文件列表
     */
    List<FileRespDTO> listByCondition(Long companyId, Long businessId, String fileCategoryCode, Integer fileType);

    /**
     * 文件保存
     */
    Long saveCompanyFile(CompanyFileReqDTO companyFileReqDTO);

    void saveCompanyFileBatch(List<CompanyFileReqDTO> companyFileReqDTOList);

    void syncCompanyFileBatch(Long companyId, Long businessId, String fileCategoryCode,
                         List<CompanyFileReqDTO> fileList);

    void updateCompanyFile(CompanyFileReqDTO companyFileReqDTO);

    void deleteFileByBusinessId(Long companyId, Long id,String fileCategoryCode);

    void deleteFileByCompanyId(Long companyId,String fileCategoryCode);

    void deleteByFileId(Long id);

    FileRespDTO getCompanyFileById(Long id);

    List<FileRespDTO> getFilesByBusinessIdsAndCategory(List<Long> businessIds, String fileCategoryCode);


}