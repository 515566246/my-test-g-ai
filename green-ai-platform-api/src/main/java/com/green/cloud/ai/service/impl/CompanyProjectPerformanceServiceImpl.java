package com.green.cloud.ai.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.green.cloud.ai.api.dto.req.*;
import com.green.cloud.ai.api.dto.resp.FileRespDTO;
import com.green.cloud.ai.api.dto.resp.ProjectPerformanceVO;
import com.green.cloud.ai.entity.CompanyProjectPerformance;
import com.green.cloud.ai.infrastructure.enums.CompanyFileCategoryEnum;
import com.green.cloud.ai.mapper.CompanyProjectPerformanceMapper;
import com.green.cloud.ai.service.CompanyFileService;
import com.green.cloud.ai.service.CompanyProjectPerformanceService;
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
 * 企业项目业绩表 服务实现类
 * </p>
 *
 * @author glei
 */
@Slf4j
@Service
public class CompanyProjectPerformanceServiceImpl implements CompanyProjectPerformanceService {

    @Autowired
    private CompanyProjectPerformanceMapper projectPerformanceMapper;

    @Autowired
    private CompanyFileService companyFileService;

    private static final String FILE_CATEGORY_CODE = CompanyFileCategoryEnum.PROJECT_PERFORMANCE.getCode();

    @Override
    @Transactional
    public Long saveProjectPerformance(ProjectPerformanceAddReqDTO addReqDTO) {
        //参数校验
        if (addReqDTO == null) {
            throw new ServiceException(500,"新增参数不能为空");
        }
        if (StringUtils.isBlank(addReqDTO.getProjectName())) {
            throw new ServiceException(500,"项目名称不能为空");
        }

        // 校验项目名称是否重复
        Long count = projectPerformanceMapper.selectCount(
                new LambdaQueryWrapper<CompanyProjectPerformance>()
                        .eq(CompanyProjectPerformance::getCompanyId, addReqDTO.getCompanyId())
                        .eq(CompanyProjectPerformance::getProjectName, addReqDTO.getProjectName())
        );
        if (count > 0) {
            throw new ServiceException(500,"项目名称已存在，请勿重复添加");
        }

        CompanyProjectPerformance entity = new CompanyProjectPerformance();
        BeanUtils.copyProperties(addReqDTO, entity);
        projectPerformanceMapper.insert(entity);

        Long performanceId = entity.getId();
        Long companyId = entity.getCompanyId();

        List<CompanyFileReqDTO> batchDtoList = new ArrayList<>();
        // 保存关联文件列表
        if (!CollectionUtils.isEmpty(addReqDTO.getFileList())) {
            for (CompanyFileReqDTO fileReqDTO : addReqDTO.getFileList()) {
                CompanyFileReqDTO dtoCopy = new CompanyFileReqDTO();
                BeanUtils.copyProperties(fileReqDTO, dtoCopy);
                dtoCopy.setCompanyId(companyId);
                dtoCopy.setBusinessId(performanceId);
                dtoCopy.setFileCategoryCode(FILE_CATEGORY_CODE);
                batchDtoList.add(dtoCopy);
            }
            companyFileService.saveCompanyFileBatch(batchDtoList);
        }

        return performanceId;
    }

    @Override
    @Transactional
    public Boolean updateProjectPerformanceById(ProjectPerformanceUpdateReqDTO updateReqDTO) {
        Long id = updateReqDTO.getId();
        CompanyProjectPerformance entity = projectPerformanceMapper.selectById(id);
        if (Objects.isNull(entity)) {
            throw new ServiceException(500, "项目业绩数据不存在");
        }

        //  校验项目名称是否重复（排除自身）
        if (StringUtils.isNotBlank(updateReqDTO.getProjectName())) {
            // 查询是否存在同名项目
            Long count = projectPerformanceMapper.selectCount(
                    new LambdaQueryWrapper<CompanyProjectPerformance>()
                            .eq(CompanyProjectPerformance::getCompanyId, entity.getCompanyId())
                            .eq(CompanyProjectPerformance::getProjectName, updateReqDTO.getProjectName())
                            .ne(CompanyProjectPerformance::getId, id)  // 排除自身
            );
            if (count > 0) {
                throw new ServiceException(500, "项目名称已存在，请修改后重试");
            }
        }


        // 更新基本信息
        BeanUtils.copyProperties(updateReqDTO, entity, "id", "createTime", "updateTime", "deleted");
        projectPerformanceMapper.updateById(entity);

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
        CompanyProjectPerformance entity = projectPerformanceMapper.selectById(id);
        if (Objects.isNull(entity)) {
            log.warn("该id:{}数据不存在", id);
            return false;
        }
        projectPerformanceMapper.deleteById(id);
        // 删除关联文件
        companyFileService.deleteFileByBusinessId(entity.getCompanyId(), id, FILE_CATEGORY_CODE);
        return true;
    }

    @Override
    @Transactional
    public Boolean deleteByCompanyId(Long companyId) {
        LambdaQueryWrapper<CompanyProjectPerformance> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(CompanyProjectPerformance::getCompanyId, companyId);
        wrapper.eq(CompanyProjectPerformance::getDeleted, 0);
        List<CompanyProjectPerformance> list = projectPerformanceMapper.selectList(wrapper);

        if (CollectionUtils.isEmpty(list)) {
            log.warn("根据 companyId={} 未查询到项目业绩数据", companyId);
            return false;
        }

        List<Long> ids = list.stream().map(CompanyProjectPerformance::getId).toList();
        projectPerformanceMapper.deleteBatchIds(ids);
        // 删除关联文件
        companyFileService.deleteFileByCompanyId(companyId, FILE_CATEGORY_CODE);
        return true;
    }

    @Override
    public ProjectPerformanceVO getProjectPerformanceById(Long id) {
        CompanyProjectPerformance entity = projectPerformanceMapper.selectById(id);
        if (Objects.isNull(entity)) {
            return null;
        }
        return buildProjectPerformanceVO(entity);
    }

    @Override
    public List<ProjectPerformanceVO> getListByCompanyId(Long companyId) {
        LambdaQueryWrapper<CompanyProjectPerformance> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(CompanyProjectPerformance::getCompanyId, companyId);
        wrapper.eq(CompanyProjectPerformance::getDeleted, 0);
        wrapper.orderByDesc(CompanyProjectPerformance::getCreateTime);
        List<CompanyProjectPerformance> list = projectPerformanceMapper.selectList(wrapper);

        if (CollectionUtils.isEmpty(list)) {
            return Collections.emptyList();
        }

        return buildProjectPerformanceVOList(list);
    }

    @Override
    public PageResult<ProjectPerformanceVO> getProjectPerformancePage(ProjectPerformancePageReqVO pageReqVO) {
        Page<CompanyProjectPerformance> page = new Page<>(pageReqVO.getPageNo(), pageReqVO.getPageSize());
        LambdaQueryWrapper<CompanyProjectPerformance> wrapper = buildQueryWrapper(pageReqVO);
        wrapper.eq(CompanyProjectPerformance::getDeleted, 0);
        wrapper.orderByDesc(CompanyProjectPerformance::getCreateTime);

        Page<CompanyProjectPerformance> pageResult = projectPerformanceMapper.selectPage(page, wrapper);
        List<CompanyProjectPerformance> records = pageResult.getRecords();

        if (CollectionUtils.isEmpty(records)) {
            return new PageResult<>(Collections.emptyList(), pageResult.getTotal());
        }

        List<ProjectPerformanceVO> resultList = buildProjectPerformanceVOList(records);
        return new PageResult<>(resultList, pageResult.getTotal());
    }

    /**
     * 构建单个VO
     */
    private ProjectPerformanceVO buildProjectPerformanceVO(CompanyProjectPerformance entity) {
        ProjectPerformanceVO vo = new ProjectPerformanceVO();
        BeanUtils.copyProperties(entity, vo);

        // 查询关联文件列表
        List<FileRespDTO> fileList = companyFileService.listByCondition(
                entity.getCompanyId(), entity.getId(), FILE_CATEGORY_CODE, null);
        vo.setFileList(fileList);

        return vo;
    }

    /**
     * 批量构建VO列表（批量查询文件，提高性能）
     */
    private List<ProjectPerformanceVO> buildProjectPerformanceVOList(List<CompanyProjectPerformance> records) {
        // 提取所有业绩ID
        List<Long> businessIds = records.stream()
                .map(CompanyProjectPerformance::getId)
                .collect(Collectors.toList());

        // 批量查询关联文件
        List<FileRespDTO> allFiles = companyFileService.getFilesByBusinessIdsAndCategory(businessIds, FILE_CATEGORY_CODE);

        // 按业务ID分组
        Map<Long, List<FileRespDTO>> fileMap = allFiles.stream()
                .collect(Collectors.groupingBy(FileRespDTO::getBusinessId));

        // 封装结果
        return records.stream()
                .map(record -> {
                    ProjectPerformanceVO vo = new ProjectPerformanceVO();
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
    private LambdaQueryWrapper<CompanyProjectPerformance> buildQueryWrapper(ProjectPerformancePageReqVO pageReqVO) {
        LambdaQueryWrapper<CompanyProjectPerformance> wrapper = Wrappers.lambdaQuery();

        if (pageReqVO.getCompanyId() != null) {
            wrapper.eq(CompanyProjectPerformance::getCompanyId, pageReqVO.getCompanyId());
        }

        if (StringUtils.isNotBlank(pageReqVO.getProjectName())) {
            wrapper.like(CompanyProjectPerformance::getProjectName, pageReqVO.getProjectName());
        }

        if (StringUtils.isNotBlank(pageReqVO.getProjectType())) {
            wrapper.eq(CompanyProjectPerformance::getProjectType, pageReqVO.getProjectType());
        }

        return wrapper;
    }
}