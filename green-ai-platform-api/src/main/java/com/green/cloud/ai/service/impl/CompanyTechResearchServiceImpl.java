package com.green.cloud.ai.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.green.cloud.ai.api.dto.req.*;
import com.green.cloud.ai.api.dto.resp.FileRespDTO;
import com.green.cloud.ai.api.dto.resp.TechResearchVO;
import com.green.cloud.ai.entity.CompanyTechResearch;
import com.green.cloud.ai.infrastructure.enums.CompanyFileCategoryEnum;
import com.green.cloud.ai.infrastructure.enums.TechProjectTypeEnum;
import com.green.cloud.ai.mapper.CompanyTechResearchMapper;
import com.green.cloud.ai.service.CompanyFileService;
import com.green.cloud.ai.service.CompanyTechResearchService;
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
 * 技术能力 服务实现类
 * </p>
 *
 * @author glei
 */
@Slf4j
@Service
public class CompanyTechResearchServiceImpl implements CompanyTechResearchService {

    @Autowired
    private CompanyTechResearchMapper researchMapper;

    @Autowired
    private CompanyFileService companyFileService;

    private static final String FILE_CATEGORY_CODE = CompanyFileCategoryEnum.TECHNICAL_CAPABILITY.getCode();

    @Override
    @Transactional
    public Long saveTechResearch(TechResearchAddReqDTO addReqDTO) {
        CompanyTechResearch entity = new CompanyTechResearch();
        BeanUtils.copyProperties(addReqDTO, entity);

        researchMapper.insert(entity);

        Long Id = entity.getId();
        Long companyId = entity.getCompanyId();

        // 保存证明材料文件列表
        List<CompanyFileReqDTO> batchDtoList = new ArrayList<>();
        // 保存关联文件列表
        if (!CollectionUtils.isEmpty(addReqDTO.getFileList())) {
            for (CompanyFileReqDTO fileReqDTO : addReqDTO.getFileList()) {
                CompanyFileReqDTO dtoCopy = new CompanyFileReqDTO();
                BeanUtils.copyProperties(fileReqDTO, dtoCopy);
                dtoCopy.setCompanyId(companyId);
                dtoCopy.setBusinessId(Id);
                dtoCopy.setFileCategoryCode(FILE_CATEGORY_CODE);
                batchDtoList.add(dtoCopy);
            }
            companyFileService.saveCompanyFileBatch(batchDtoList);
        }

        return Id;
    }

    @Override
    @Transactional
    public Boolean updateTechResearchById(TechResearchUpdateReqDTO updateReqDTO) {
        Long id = updateReqDTO.getId();
        CompanyTechResearch entity = researchMapper.selectById(id);
        if (Objects.isNull(entity)) {
            throw new ServiceException(500, "科研项目业绩数据不存在");
        }

        // 更新基本信息
        BeanUtils.copyProperties(updateReqDTO, entity, "id", "createTime", "updateTime", "deleted");
        researchMapper.updateById(entity);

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
        CompanyTechResearch entity = researchMapper.selectById(id);
        if (Objects.isNull(entity)) {
            log.warn("该id:{}数据不存在", id);
            return false;
        }
        researchMapper.deleteById(id);
        // 删除证明材料文件
        companyFileService.deleteFileByBusinessId(entity.getCompanyId(), id, FILE_CATEGORY_CODE);
        return true;
    }

    @Override
    @Transactional
    public Boolean deleteByCompanyId(Long companyId) {
        LambdaQueryWrapper<CompanyTechResearch> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(CompanyTechResearch::getCompanyId, companyId);
        wrapper.eq(CompanyTechResearch::getDeleted, 0);
        List<CompanyTechResearch> list = researchMapper.selectList(wrapper);

        if (CollectionUtils.isEmpty(list)) {
            log.warn("根据 companyId={} 未查询到科研项目业绩数据", companyId);
            return false;
        }

        List<Long> ids = list.stream().map(CompanyTechResearch::getId).toList();
        researchMapper.deleteBatchIds(ids);
        // 删除关联文件
        companyFileService.deleteFileByCompanyId(companyId, FILE_CATEGORY_CODE);
        return true;
    }

    @Override
    public TechResearchVO getTechResearchById(Long id) {
        CompanyTechResearch entity = researchMapper.selectById(id);
        if (Objects.isNull(entity)) {
            return null;
        }
        return buildTechResearchVO(entity);
    }

    @Override
    public List<TechResearchVO> getListByCompanyId(Long companyId) {
        LambdaQueryWrapper<CompanyTechResearch> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(CompanyTechResearch::getCompanyId, companyId);
        wrapper.eq(CompanyTechResearch::getDeleted, 0);
        wrapper.orderByDesc(CompanyTechResearch::getCreateTime);
        List<CompanyTechResearch> list = researchMapper.selectList(wrapper);

        if (CollectionUtils.isEmpty(list)) {
            return Collections.emptyList();
        }

        return buildTechResearchVOList(list);
    }

    @Override
    public PageResult<TechResearchVO> getTechResearchPage(TechResearchPageReqVO pageReqVO) {
        Page<CompanyTechResearch> page = new Page<>(pageReqVO.getPageNo(), pageReqVO.getPageSize());
        LambdaQueryWrapper<CompanyTechResearch> wrapper = buildQueryWrapper(pageReqVO);
        wrapper.eq(CompanyTechResearch::getDeleted, 0);
        wrapper.orderByDesc(CompanyTechResearch::getCreateTime);

        Page<CompanyTechResearch> pageResult = researchMapper.selectPage(page, wrapper);
        List<CompanyTechResearch> records = pageResult.getRecords();

        if (CollectionUtils.isEmpty(records)) {
            return new PageResult<>(Collections.emptyList(), pageResult.getTotal());
        }

        List<TechResearchVO> resultList = buildTechResearchVOList(records);
        return new PageResult<>(resultList, pageResult.getTotal());
    }

    @Override
    @Transactional
    public List<Long> batchSaveTechResearch(List<TechResearchAddReqDTO> addReqDTOList) {
        if (CollectionUtils.isEmpty(addReqDTOList)) {
            return Collections.emptyList();
        }

        List<Long> ids = new ArrayList<>();
        for (TechResearchAddReqDTO addReqDTO : addReqDTOList) {
            Long id = saveTechResearch(addReqDTO);
            ids.add(id);
        }
        return ids;
    }

    /**
     * 构建单个VO
     */
    private TechResearchVO buildTechResearchVO(CompanyTechResearch entity) {
        TechResearchVO vo = new TechResearchVO();
        BeanUtils.copyProperties(entity, vo);

        vo.setProjectTypeName(TechProjectTypeEnum.fromCode(entity.getProjectType()).getDescription());
        // 查询证明材料文件列表
        List<FileRespDTO> fileList = companyFileService.listByCondition(
                entity.getCompanyId(), entity.getId(), FILE_CATEGORY_CODE, null);
        vo.setFileList(fileList);

        return vo;
    }

    /**
     * 批量构建VO列表
     */
    private List<TechResearchVO> buildTechResearchVOList(List<CompanyTechResearch> records) {
        // 提取所有业绩ID
        List<Long> businessIds = records.stream()
                .map(CompanyTechResearch::getId)
                .collect(Collectors.toList());

        // 批量查询关联文件
        List<FileRespDTO> allFiles = companyFileService.getFilesByBusinessIdsAndCategory(businessIds, FILE_CATEGORY_CODE);

        // 按业务ID分组
        Map<Long, List<FileRespDTO>> fileMap = allFiles.stream()
                .collect(Collectors.groupingBy(FileRespDTO::getBusinessId));

        // 封装结果
        return records.stream()
                .map(record -> {
                    TechResearchVO vo = new TechResearchVO();
                    BeanUtils.copyProperties(record, vo);
                    vo.setProjectTypeName(TechProjectTypeEnum.fromCode(record.getProjectType()).getDescription());
                    List<FileRespDTO> files = fileMap.getOrDefault(record.getId(), Collections.emptyList());
                    vo.setFileList(files);
                    return vo;
                })
                .collect(Collectors.toList());
    }

    /**
     * 构建查询条件
     */
    private LambdaQueryWrapper<CompanyTechResearch> buildQueryWrapper(TechResearchPageReqVO pageReqVO) {
        LambdaQueryWrapper<CompanyTechResearch> wrapper = Wrappers.lambdaQuery();

        if (pageReqVO.getCompanyId() != null) {
            wrapper.eq(CompanyTechResearch::getCompanyId, pageReqVO.getCompanyId());
        }

        if (StringUtils.isNotBlank(pageReqVO.getProjectName())) {
            wrapper.like(CompanyTechResearch::getProjectName, pageReqVO.getProjectName());
        }

        if (pageReqVO.getProjectType() != null) {
            wrapper.eq(CompanyTechResearch::getProjectType, pageReqVO.getProjectType());
        }

        if (StringUtils.isNotBlank(pageReqVO.getResearchUnit())) {
            wrapper.like(CompanyTechResearch::getResearchUnit, pageReqVO.getResearchUnit());
        }

        if (StringUtils.isNotBlank(pageReqVO.getAchievementRelation())) {
            wrapper.eq(CompanyTechResearch::getAchievementRelation, pageReqVO.getAchievementRelation());
        }

        return wrapper;
    }
}