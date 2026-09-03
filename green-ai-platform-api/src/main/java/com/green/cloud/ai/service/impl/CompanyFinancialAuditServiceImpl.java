package com.green.cloud.ai.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.green.cloud.ai.api.dto.req.*;
import com.green.cloud.ai.api.dto.resp.FileRespDTO;
import com.green.cloud.ai.api.dto.resp.FinancialAuditVO;
import com.green.cloud.ai.entity.CompanyFinancialAudit;
import com.green.cloud.ai.infrastructure.enums.CompanyFileCategoryEnum;
import com.green.cloud.ai.mapper.CompanyFinancialAuditMapper;
import com.green.cloud.ai.service.CompanyFileService;
import com.green.cloud.ai.service.CompanyFinancialAuditService;
import com.green.cloud.framework.common.exception.ServiceException;
import com.green.cloud.framework.common.pojo.PageResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.stream.Collectors;

/**
 * <p>
 * 财务审计信息表 服务实现类
 * </p>
 *
 * @author glei
 */
@Slf4j
@Service
public class CompanyFinancialAuditServiceImpl implements CompanyFinancialAuditService {

    @Autowired
    private CompanyFinancialAuditMapper financialAuditMapper;

    @Autowired
    private CompanyFileService companyFileService;

    private static final String FILE_CATEGORY_CODE = CompanyFileCategoryEnum.FINANCIAL_AUDIT.getCode();

    @Override
    @Transactional
    public Long saveFinancialAudit(FinancialAuditAddReqDTO addReqDTO) {
        // 校验同一企业同一年份是否已存在
        checkDuplicateYear(addReqDTO.getCompanyId(), addReqDTO.getFinancialYear(), null);

        CompanyFinancialAudit entity = new CompanyFinancialAudit();
        BeanUtils.copyProperties(addReqDTO, entity);
        financialAuditMapper.insert(entity);

        Long auditId = entity.getId();
        Long companyId = entity.getCompanyId();

        // 保存证明材料文件列表
        List<CompanyFileReqDTO> batchDtoList = new ArrayList<>();
        // 保存关联文件列表
        if (!CollectionUtils.isEmpty(addReqDTO.getFileList())) {
            for (CompanyFileReqDTO fileReqDTO : addReqDTO.getFileList()) {
                CompanyFileReqDTO dtoCopy = new CompanyFileReqDTO();
                BeanUtils.copyProperties(fileReqDTO, dtoCopy);
                dtoCopy.setCompanyId(companyId);
                dtoCopy.setBusinessId(auditId);
                dtoCopy.setFileCategoryCode(FILE_CATEGORY_CODE);
                batchDtoList.add(dtoCopy);
            }
            companyFileService.saveCompanyFileBatch(batchDtoList);
        }


        return auditId;
    }

    @Override
    @Transactional
    public Boolean updateFinancialAuditById(FinancialAuditUpdateReqDTO updateReqDTO) {
        Long id = updateReqDTO.getId();
        CompanyFinancialAudit entity = financialAuditMapper.selectById(id);
        if (Objects.isNull(entity)) {
            throw new ServiceException(500, "财务审计信息不存在");
        }

        // 如果年份变更，校验是否重复
        if (updateReqDTO.getFinancialYear() != null && 
            !updateReqDTO.getFinancialYear().equals(entity.getFinancialYear())) {
            checkDuplicateYear(entity.getCompanyId(), updateReqDTO.getFinancialYear(), id);
        }

        BeanUtils.copyProperties(updateReqDTO, entity, "id", "createTime", "updateTime", "deleted");
        financialAuditMapper.updateById(entity);

        List<CompanyFileReqDTO> fileList = updateReqDTO.getFileList();
        // 更新文件列表
        if (!CollectionUtils.isEmpty(fileList)) {
            companyFileService.syncCompanyFileBatch(entity.getCompanyId(),id, FILE_CATEGORY_CODE, fileList);
        }

        return true;
    }

    @Override
    @Transactional
    public Boolean deleteById(Long id) {
        CompanyFinancialAudit entity = financialAuditMapper.selectById(id);
        if (Objects.isNull(entity)) {
            log.warn("该id:{}数据不存在", id);
            return false;
        }
        financialAuditMapper.deleteById(id);
        companyFileService.deleteFileByBusinessId(entity.getCompanyId(), id, FILE_CATEGORY_CODE);
        return true;
    }

    @Override
    @Transactional
    public Boolean deleteByCompanyId(Long companyId) {
        LambdaQueryWrapper<CompanyFinancialAudit> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(CompanyFinancialAudit::getCompanyId, companyId);
        wrapper.eq(CompanyFinancialAudit::getDeleted, 0);
        List<CompanyFinancialAudit> list = financialAuditMapper.selectList(wrapper);

        if (CollectionUtils.isEmpty(list)) {
            log.warn("根据 companyId={} 未查询到财务审计信息", companyId);
            return false;
        }

        List<Long> ids = list.stream().map(CompanyFinancialAudit::getId).toList();
        financialAuditMapper.deleteBatchIds(ids);
        companyFileService.deleteFileByCompanyId(companyId, FILE_CATEGORY_CODE);
        return true;
    }

    @Override
    public FinancialAuditVO getFinancialAuditById(Long id) {
        CompanyFinancialAudit entity = financialAuditMapper.selectById(id);
        if (Objects.isNull(entity)) {
            return null;
        }
        return buildFinancialAuditVO(entity);
    }

    @Override
    public List<FinancialAuditVO> getListByCompanyId(Long companyId) {
        LambdaQueryWrapper<CompanyFinancialAudit> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(CompanyFinancialAudit::getCompanyId, companyId);
        wrapper.eq(CompanyFinancialAudit::getDeleted, 0);
        wrapper.orderByDesc(CompanyFinancialAudit::getFinancialYear);
        List<CompanyFinancialAudit> list = financialAuditMapper.selectList(wrapper);

        if (CollectionUtils.isEmpty(list)) {
            return Collections.emptyList();
        }

        return buildFinancialAuditVOList(list);
    }

    @Override
    public FinancialAuditVO getByCompanyIdAndYear(Long companyId, Integer financialYear) {
        LambdaQueryWrapper<CompanyFinancialAudit> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(CompanyFinancialAudit::getCompanyId, companyId);
        wrapper.eq(CompanyFinancialAudit::getFinancialYear, financialYear);
        wrapper.eq(CompanyFinancialAudit::getDeleted, 0);
        CompanyFinancialAudit entity = financialAuditMapper.selectOne(wrapper);
        if (Objects.isNull(entity)) {
            return null;
        }
        return buildFinancialAuditVO(entity);
    }

    @Override
    public PageResult<FinancialAuditVO> getFinancialAuditPage(FinancialAuditPageReqVO pageReqVO) {
        Page<CompanyFinancialAudit> page = new Page<>(pageReqVO.getPageNo(), pageReqVO.getPageSize());
        LambdaQueryWrapper<CompanyFinancialAudit> wrapper = buildQueryWrapper(pageReqVO);
        wrapper.eq(CompanyFinancialAudit::getDeleted, 0);
        wrapper.orderByDesc(CompanyFinancialAudit::getFinancialYear);

        Page<CompanyFinancialAudit> pageResult = financialAuditMapper.selectPage(page, wrapper);
        List<CompanyFinancialAudit> records = pageResult.getRecords();

        if (CollectionUtils.isEmpty(records)) {
            return new PageResult<>(Collections.emptyList(), pageResult.getTotal());
        }

        List<FinancialAuditVO> resultList = buildFinancialAuditVOList(records);
        return new PageResult<>(resultList, pageResult.getTotal());
    }

    @Override
    @Transactional
    public List<Long> batchSaveFinancialAudit(List<FinancialAuditAddReqDTO> addReqDTOList) {
        if (CollectionUtils.isEmpty(addReqDTOList)) {
            return Collections.emptyList();
        }

        List<Long> ids = new ArrayList<>();
        for (FinancialAuditAddReqDTO addReqDTO : addReqDTOList) {
            Long id = saveFinancialAudit(addReqDTO);
            ids.add(id);
        }
        return ids;
    }

    /**
     * 校验同一企业同一年份是否重复
     */
    private void checkDuplicateYear(Long companyId, Integer financialYear, Long excludeId) {
        LambdaQueryWrapper<CompanyFinancialAudit> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(CompanyFinancialAudit::getCompanyId, companyId);
        wrapper.eq(CompanyFinancialAudit::getFinancialYear, financialYear);
        wrapper.eq(CompanyFinancialAudit::getDeleted, 0);
        if (excludeId != null) {
            wrapper.ne(CompanyFinancialAudit::getId, excludeId);
        }
        Long count = financialAuditMapper.selectCount(wrapper);
        if (count > 0) {
            throw new ServiceException(500, "该企业 " + financialYear + " 年度的财务审计信息已存在");
        }
    }

    /**
     * 构建单个VO
     */
    private FinancialAuditVO buildFinancialAuditVO(CompanyFinancialAudit entity) {
        FinancialAuditVO vo = new FinancialAuditVO();
        BeanUtils.copyProperties(entity, vo);

        List<FileRespDTO> fileList = companyFileService.listByCondition(
                entity.getCompanyId(), entity.getId(), FILE_CATEGORY_CODE, null);
        vo.setFileList(fileList);

        return vo;
    }

    /**
     * 批量构建VO列表
     */
    private List<FinancialAuditVO> buildFinancialAuditVOList(List<CompanyFinancialAudit> records) {
        List<Long> businessIds = records.stream()
                .map(CompanyFinancialAudit::getId)
                .collect(Collectors.toList());

        List<FileRespDTO> allFiles = companyFileService.getFilesByBusinessIdsAndCategory(businessIds, FILE_CATEGORY_CODE);

        Map<Long, List<FileRespDTO>> fileMap = allFiles.stream()
                .collect(Collectors.groupingBy(FileRespDTO::getBusinessId));

        return records.stream()
                .map(record -> {
                    FinancialAuditVO vo = new FinancialAuditVO();
                    BeanUtils.copyProperties(record, vo);
                    List<FileRespDTO> files = fileMap.getOrDefault(record.getId(), Collections.emptyList());
                    vo.setFileList(files);
                    return vo;
                })
                .collect(Collectors.toList());
    }

    /**
     * 构建查询条件
     */
    private LambdaQueryWrapper<CompanyFinancialAudit> buildQueryWrapper(FinancialAuditPageReqVO pageReqVO) {
        LambdaQueryWrapper<CompanyFinancialAudit> wrapper = Wrappers.lambdaQuery();

        if (pageReqVO.getCompanyId() != null) {
            wrapper.eq(CompanyFinancialAudit::getCompanyId, pageReqVO.getCompanyId());
        }

        if (pageReqVO.getFinancialYear() != null) {
            wrapper.eq(CompanyFinancialAudit::getFinancialYear, pageReqVO.getFinancialYear());
        }

        if (StringUtils.isNotBlank(pageReqVO.getAuditFirm())) {
            wrapper.like(CompanyFinancialAudit::getAuditFirm, pageReqVO.getAuditFirm());
        }

        if (StringUtils.isNotBlank(pageReqVO.getAuditBatchNo())) {
            wrapper.like(CompanyFinancialAudit::getAuditBatchNo, pageReqVO.getAuditBatchNo());
        }

        return wrapper;
    }
}