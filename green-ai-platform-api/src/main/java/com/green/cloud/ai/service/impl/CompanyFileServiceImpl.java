package com.green.cloud.ai.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.green.cloud.ai.api.dto.req.CompanyFileReqDTO;
import com.green.cloud.ai.api.dto.resp.FileRespDTO;
import com.green.cloud.ai.entity.CompanyFile;
import com.green.cloud.ai.infrastructure.enums.CompanyFileCategoryEnum;
import com.green.cloud.ai.mapper.CompanyFileMapper;
import com.green.cloud.ai.service.CompanyFileService;
import com.green.cloud.framework.common.exception.ServiceException;
import com.green.cloud.framework.mybatis.core.mapper.BaseMapperX;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 企业文件服务实现类
 */
@Slf4j
@Service
public class CompanyFileServiceImpl implements CompanyFileService {

    @Autowired
    private CompanyFileMapper companyFileMapper;

    @Override
    public List<FileRespDTO> listByCondition(Long companyId, Long businessId, String fileCategoryCode, Integer fileType) {
        LambdaQueryWrapper<CompanyFile> wrapper = new LambdaQueryWrapper<>();
        
        wrapper.eq(companyId != null, CompanyFile::getCompanyId, companyId)
               .eq(businessId != null, CompanyFile::getBusinessId, businessId)
               .eq(StringUtils.hasText(fileCategoryCode), CompanyFile::getFileCategoryCode, fileCategoryCode)
               .eq(fileType != null, CompanyFile::getFileType, fileType)
               .orderByDesc(CompanyFile::getCreateTime);

        List<CompanyFile> companyFiles = companyFileMapper.selectList(wrapper);

        // 如果查询结果为空，返回空列表
        if (CollectionUtils.isEmpty(companyFiles)) {
            log.info("业务ID {} 下没有关联文件", businessId);
            return Collections.emptyList();
        }

        // 进行字段映射
        List<FileRespDTO> resultList = companyFiles.stream()
                .map(this::convertToFileRespDTO).toList();

        log.info("查询到业务ID {} 下的 {} 个文件", businessId, resultList.size());

        return resultList;
    }


    /**
     * 将 CompanyFile 转换为 FileRespDTO
     */
    private FileRespDTO convertToFileRespDTO(CompanyFile companyFile) {
        if (companyFile == null) {
            return null;
        }

        FileRespDTO dto = new FileRespDTO();

        BeanUtils.copyProperties(companyFile, dto);

        return dto;
    }


    @Override
    public Long saveCompanyFile(CompanyFileReqDTO companyFileReqDTO) {
        CompanyFile companyFile = new CompanyFile();
        BeanUtils.copyProperties(companyFileReqDTO,companyFile);
        companyFileMapper.insert(companyFile);
        return companyFile.getId();
    }

    @Override
    public void saveCompanyFileBatch(List<CompanyFileReqDTO> companyFileReqDTOList) {
        if (CollectionUtils.isEmpty(companyFileReqDTOList)) {
            return ;
        }

        List<CompanyFile> companyFileList = new ArrayList<>();
        for (CompanyFileReqDTO dto : companyFileReqDTOList) {
            CompanyFile companyFile = new CompanyFile();
            BeanUtils.copyProperties(dto, companyFile);
            companyFileList.add(companyFile);
        }
        companyFileMapper.insertBatch(companyFileList);
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public void syncCompanyFileBatch(Long companyId, Long businessId, String fileCategoryCode,
                                     List<CompanyFileReqDTO> fileList) {
        if (companyId == null || businessId == null) {
            return;
        }

        // 1. 查询数据库中现有的文件列表
        List<CompanyFile> dbFileList = companyFileMapper.selectList(
                new LambdaQueryWrapper<CompanyFile>()
                        .eq(CompanyFile::getCompanyId, companyId)
                        .eq(CompanyFile::getBusinessId, businessId)
                        .eq(CompanyFile::getFileCategoryCode, fileCategoryCode)
        );

        // 2. 数据库现有文件的ID集合
        Set<Long> dbFileIds = dbFileList.stream()
                .map(CompanyFile::getId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        // 3. 请求中传入的文件ID集合（只收集有ID的）
        Set<Long> requestFileIds = new HashSet<>();
        List<CompanyFile> toInsertList = new ArrayList<>();

        if (!CollectionUtils.isEmpty(fileList)) {
            for (CompanyFileReqDTO dto : fileList) {
                if (dto.getFileId() != null && dto.getFileId() > 0) {
                    // 有ID：记录到集合中，不做更新
                    requestFileIds.add(dto.getFileId());
                } else {
                    // 无ID：需要新增
                    CompanyFile file = new CompanyFile();
                    BeanUtils.copyProperties(dto, file);
                    file.setCompanyId(companyId);
                    file.setBusinessId(businessId);
                    file.setFileCategoryCode(fileCategoryCode);
                    toInsertList.add(file);
                }
            }
        }

        // 4. 计算需要删除的ID：数据库有，但请求中没有的
        Set<Long> toDeleteIds = new HashSet<>(dbFileIds);
        toDeleteIds.removeAll(requestFileIds);

        // 5. 批量删除
        if (!toDeleteIds.isEmpty()) {
            companyFileMapper.deleteBatchIds(toDeleteIds);
            log.info("批量删除文件, businessId={}, 删除数量={}, 删除ID={}",
                    businessId, toDeleteIds.size(), toDeleteIds);
        }

        // 6. 批量新增（分批处理）
        if (!toInsertList.isEmpty()) {
            companyFileMapper.insertBatch(toInsertList);
            log.info("批量新增文件, businessId={}, 新增数量={}", businessId, toInsertList.size());
        }
    }

    @Override
    public void updateCompanyFile(CompanyFileReqDTO companyFileReqDTO) {
        if (companyFileReqDTO.getFileId() == null) {
            log.error("修改操作缺少ID，跳过：{}", companyFileReqDTO);
            throw  new ServiceException(500,"文件id不能为空");
        }
        CompanyFile companyFile = companyFileMapper.selectById(companyFileReqDTO.getFileId());
        if(Objects.isNull(companyFile)){
            throw  new ServiceException(500,"该文件不存在");
        }
        companyFile.setFileName(companyFileReqDTO.getFileName());
        companyFile.setFilePath(companyFileReqDTO.getFilePath());
        companyFile.setFileSuffix(companyFileReqDTO.getFileSuffix());
        companyFile.setFileType(companyFileReqDTO.getFileType());
        companyFile.setRemark(companyFileReqDTO.getRemark());

        companyFileMapper.updateById(companyFile);
        log.info("修改文件结束：{}", companyFile);
    }

    @Override
    public void deleteFileByBusinessId(Long companyId, Long businessId, String fileCategoryCode) {
        // 1. 参数校验
        if (businessId == null) {
            log.warn("业务ID为空，无法删除文件");
            throw new ServiceException(500,"业务ID不能为空");
        }

        // 2. 构建查询条件
        LambdaQueryWrapper<CompanyFile> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CompanyFile::getBusinessId, businessId);
        wrapper.eq(CompanyFile::getCompanyId, companyId);
        wrapper.eq(CompanyFile::getFileCategoryCode, fileCategoryCode);
        wrapper.eq(CompanyFile::getDeleted, 0);

        // 3. 查询要删除的文件列表
        List<CompanyFile> fileList = companyFileMapper.selectList(wrapper);
        if (CollectionUtils.isEmpty(fileList)) {
            log.info("业务ID {} 下没有关联文件需要删除", businessId);
            return;
        }
        // 4. 执行删除
        companyFileMapper.delete(wrapper);
    }

    @Override
    public void deleteFileByCompanyId(Long companyId,String fileCategoryCode) {
        // 1. 参数校验
        if (companyId == null) {
            log.warn("企业ID为空，无法删除文件");
            throw new ServiceException(500,"企业ID不能为空");
        }

        // 2. 构建查询条件
        LambdaQueryWrapper<CompanyFile> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CompanyFile::getCompanyId, companyId);
        wrapper.eq(CompanyFile::getFileCategoryCode, fileCategoryCode);

        wrapper.eq(CompanyFile::getDeleted, 0);

        // 3. 查询要删除的文件列表
        List<CompanyFile> fileList = companyFileMapper.selectList(wrapper);
        if (CollectionUtils.isEmpty(fileList)) {
            log.info("企业ID {} 下没有关联文件需要删除", companyId);
            return;
        }
        // 4. 执行删除
        companyFileMapper.delete(wrapper);
    }

    @Override
    public void deleteByFileId(Long id) {
        CompanyFile companyFile = companyFileMapper.selectById(id);
        if(Objects.isNull(companyFile)){
            log.warn("文件ID为空，无法删除文件");
           return;
        }
        companyFileMapper.deleteById(id);
    }

    @Override
    public FileRespDTO getCompanyFileById(Long id) {
        CompanyFile companyFile = companyFileMapper.selectById(id);

        if(Objects.isNull(companyFile)){
            return null;
        }
        FileRespDTO fileRespDTO = new FileRespDTO();
        BeanUtils.copyProperties(companyFile,FileRespDTO.class);
        return fileRespDTO;
    }



    /**
     * 根据业务ID列表和文件大类编码查询文件列表
     */
    @Override
    public List<FileRespDTO> getFilesByBusinessIdsAndCategory(List<Long> businessIds, String fileCategoryCode) {
        if (CollectionUtils.isEmpty(businessIds)) {
            log.info("业务ID列表为空，无需查询文件");
            return Collections.emptyList();
        }

        LambdaQueryWrapper<CompanyFile> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(CompanyFile::getBusinessId, businessIds)
                .eq(CompanyFile::getFileCategoryCode, fileCategoryCode)
                .eq(CompanyFile::getDeleted, 0)
                .orderByDesc(CompanyFile::getCreateTime);

        List<CompanyFile> companyFiles = companyFileMapper.selectList(wrapper);

        if (CollectionUtils.isEmpty(companyFiles)) {
            log.info("业务ID列表 {} 下没有大类为 {} 的关联文件", businessIds, fileCategoryCode);
            return Collections.emptyList();
        }

        // 转换为FileRespDTO
        List<FileRespDTO> resultList = companyFiles.stream()
                .map(this::convertToFileRespDTO)
                .collect(Collectors.toList());

        log.info("查询到业务ID列表下的 {} 个文件，文件大类：{}", resultList.size(), fileCategoryCode);

        return resultList;
    }

}