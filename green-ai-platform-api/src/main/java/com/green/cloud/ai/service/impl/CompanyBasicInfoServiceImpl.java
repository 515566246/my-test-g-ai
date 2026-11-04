package com.green.cloud.ai.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.green.cloud.ai.api.dto.req.*;
import com.green.cloud.ai.api.dto.resp.FileRespDTO;
import com.green.cloud.ai.entity.CompanyBasicInfo;
import com.green.cloud.ai.entity.CompanyFile;
import com.green.cloud.ai.infrastructure.enums.CompanyFileCategoryEnum;
import com.green.cloud.ai.mapper.CompanyBasicInfoMapper;
import com.green.cloud.ai.service.CompanyBasicInfoService;
import com.green.cloud.ai.service.CompanyFileService;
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
 * 企业基本信息表 服务实现类
 * </p>
 *
 * @author glei
 */
@Slf4j
@Service
public class CompanyBasicInfoServiceImpl  implements CompanyBasicInfoService {

    @Autowired
    private CompanyBasicInfoMapper basicInfoMapper;

    @Autowired
    private CompanyFileService companyFileService;

    @Override
    public CompanyBasicInfoVO getByCompanyId(Long companyId) {
        LambdaQueryWrapper<CompanyBasicInfo> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(CompanyBasicInfo::getCompanyId, companyId);
        wrapper.eq(CompanyBasicInfo::getDeleted, 0);
        CompanyBasicInfo companyBasicInfo = basicInfoMapper.selectOne(wrapper);
        if(Objects.isNull(companyBasicInfo)){
            log.warn("该企业ID:{}数据不存在",companyId);
            return null;
        }
        CompanyBasicInfoVO companyBasicInfoVO = new CompanyBasicInfoVO();
        BeanUtils.copyProperties(companyBasicInfo,companyBasicInfoVO);

        Long businessId = companyBasicInfo.getId();
        List<FileRespDTO> fileRespDTOS = companyFileService.listByCondition(companyId, businessId, CompanyFileCategoryEnum.BASIC_INFO.getCode(), null);
        FileRespDTO fileRespDTO = fileRespDTOS.get(0);
        companyBasicInfoVO.setFileRespDTO(fileRespDTO);
        return companyBasicInfoVO;
    }

    @Override
    public PageResult<CompanyBasicInfoVO> getCompanyBasicInfoPage(CompanyBasicInfoPageReqVO pageReqVO) {
        Page<CompanyBasicInfo> page = new Page<>(pageReqVO.getPageNo(), pageReqVO.getPageSize());
        LambdaQueryWrapper<CompanyBasicInfo> wrapper = buildQueryWrapper(pageReqVO);
        wrapper.eq(CompanyBasicInfo::getDeleted, 0);
        wrapper.orderByDesc(CompanyBasicInfo::getCreateTime);

        Page<CompanyBasicInfo> pageResult = basicInfoMapper.selectPage(page, wrapper);
        List<CompanyBasicInfo> records = pageResult.getRecords();

        // 如果查询结果为空，直接返回
        if (CollectionUtils.isEmpty(records)) {
            return new PageResult<>(Collections.emptyList(), pageResult.getTotal());
        }

        //  提取所有基本信息ID列表
        List<Long> basicInfoIds = records.stream()
                .map(CompanyBasicInfo::getId)
                .collect(Collectors.toList());

        //  批量查询关联的文件
        List<FileRespDTO> allFiles =companyFileService.getFilesByBusinessIdsAndCategory(basicInfoIds, CompanyFileCategoryEnum.BASIC_INFO.getCode());

        //  将文件按业务ID分组
        Map<Long, List<FileRespDTO>> fileMap = allFiles.stream()
                .collect(Collectors.groupingBy(FileRespDTO::getBusinessId));

        //  封装结果
        List<CompanyBasicInfoVO> resultList = records.stream()
                .map(record -> {
                    CompanyBasicInfoVO vo = new CompanyBasicInfoVO();
                    // 复制基本信息
                    BeanUtils.copyProperties(record, vo);
                    // 获取该ID对应的文件列表
                    List<FileRespDTO> files = fileMap.getOrDefault(record.getId(), Collections.emptyList());
                    // 或者封装为文件列表
                    vo.setFileRespDTO(files.get(0));
                    return vo;
                }).toList();

        return new PageResult<>(resultList, pageResult.getTotal());
    }

    @Transactional
    @Override
    public Long saveBasicInfo(BasicInfoAddReqDTO createReqDTO) {
        CompanyBasicInfo companyBasicInfo = new CompanyBasicInfo();
        BeanUtils.copyProperties(createReqDTO,companyBasicInfo);
        basicInfoMapper.insert(companyBasicInfo);
        Long basicInfoId = companyBasicInfo.getId();
        //相关文件保存
        CompanyFileReqDTO companyFileReqDTO = createReqDTO.getCompanyFileReqDTO();
        companyFileReqDTO.setCompanyId(companyBasicInfo.getCompanyId());
        companyFileReqDTO.setBusinessId(basicInfoId);
        companyFileReqDTO.setFileCategoryCode(CompanyFileCategoryEnum.BASIC_INFO.getCode());
        companyFileService.saveCompanyFile(createReqDTO.getCompanyFileReqDTO());
        return basicInfoId;
    }

    @Transactional
    @Override
    public Boolean updateBasicInfoById(BasicInfoUpdateReqDTO updateReqDTO) {
        //根据id 查询
        Long id = updateReqDTO.getId();
        CompanyFileReqDTO companyFileReqDTO = updateReqDTO.getCompanyFileReqDTO();
        //修改的内容赋值
        CompanyBasicInfo companyBasicInfo = basicInfoMapper.selectById(id);
        BeanUtils.copyProperties(updateReqDTO, companyBasicInfo,
                "id", "createTime", "updateTime", "deleted");
        basicInfoMapper.updateById(companyBasicInfo);

        //文件修改
        if (companyFileReqDTO != null) {
            // 设置企业ID和业务ID
            Long fileId = companyFileReqDTO.getFileId();
            if(Objects.isNull(fileId)){
                throw new ServiceException(500,"文件id不能为空");
            }
            companyFileReqDTO.setCompanyId(companyBasicInfo.getCompanyId());
            companyFileReqDTO.setBusinessId(companyBasicInfo.getId());
            companyFileService.updateCompanyFile(companyFileReqDTO);
        }
        return true;
    }

    @Transactional
    @Override
    public Boolean deleteById(Long id) {
        CompanyBasicInfo companyBasicInfo = basicInfoMapper.selectById(id);
        if(Objects.isNull(companyBasicInfo)){
            log.warn("该id:{}数据不存在",id);
            return false;
        }
        Long companyId = companyBasicInfo.getCompanyId();
        basicInfoMapper.deleteById(id);
        companyFileService.deleteFileByBusinessId(companyId,id,CompanyFileCategoryEnum.BASIC_INFO.getCode());
        return true;
    }

    @Transactional
    @Override
    public Boolean deleteByCompanyId(Long companyId) {
        // 1. 先根据 companyId 查询企业基本信息
        LambdaQueryWrapper<CompanyBasicInfo> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(CompanyBasicInfo::getCompanyId, companyId);
        wrapper.eq(CompanyBasicInfo::getDeleted, 0);
        List<CompanyBasicInfo> basicInfoList = basicInfoMapper.selectList(wrapper);

        if (basicInfoList.size()==0) {
            log.warn("根据 companyId={} 未查询到企业基本信息", companyId);
            return false;
        }

        List<Long> ids = basicInfoList.stream()
                .map(CompanyBasicInfo::getId).toList();
        basicInfoMapper.deleteByIds(ids);
        //删除文件
        companyFileService.deleteFileByCompanyId(companyId,CompanyFileCategoryEnum.BASIC_INFO.getCode());
        return true;
    }

    @Override
    public CompanyBasicInfoVO getCompanyBasicInfoById(Long id) {
        CompanyBasicInfo companyBasicInfo = basicInfoMapper.selectById(id);
        Long companyId = companyBasicInfo.getCompanyId();
        CompanyBasicInfoVO companyBasicInfoVO = new CompanyBasicInfoVO();
        BeanUtils.copyProperties(companyBasicInfo,companyBasicInfoVO);

        List<FileRespDTO> fileRespDTOS = companyFileService.listByCondition(companyId, id, CompanyFileCategoryEnum.BASIC_INFO.getCode(), null);
        FileRespDTO fileRespDTO = fileRespDTOS.get(0);
        companyBasicInfoVO.setFileRespDTO(fileRespDTO);

        return companyBasicInfoVO;
    }


    /**
     * 构建查询条件
     *
     * @param pageReqVO 分页请求参数
     * @return 查询条件
     */
    private LambdaQueryWrapper<CompanyBasicInfo> buildQueryWrapper(CompanyBasicInfoPageReqVO pageReqVO) {
        LambdaQueryWrapper<CompanyBasicInfo> wrapper = Wrappers.lambdaQuery();
        
        if (pageReqVO.getCompanyId() != null) {
            wrapper.eq(CompanyBasicInfo::getCompanyId, pageReqVO.getCompanyId());
        }
        
        if (StringUtils.isNotBlank(pageReqVO.getEnterpriseName())) {
            wrapper.like(CompanyBasicInfo::getEnterpriseName, pageReqVO.getEnterpriseName());
        }
        
        if (StringUtils.isNotBlank(pageReqVO.getUnifiedSocialCreditCode())) {
            wrapper.eq(CompanyBasicInfo::getUnifiedSocialCreditCode, pageReqVO.getUnifiedSocialCreditCode());
        }
        
        if (StringUtils.isNotBlank(pageReqVO.getLegalRepresentative())) {
            wrapper.eq(CompanyBasicInfo::getLegalRepresentative, pageReqVO.getLegalRepresentative());
        }
        
        if (StringUtils.isNotBlank(pageReqVO.getRegisteredAddress())) {
            wrapper.like(CompanyBasicInfo::getRegisteredAddress, pageReqVO.getRegisteredAddress());
        }
        
        if (StringUtils.isNotBlank(pageReqVO.getUltimateParentCompanyName())) {
            wrapper.like(CompanyBasicInfo::getUltimateParentCompanyName, pageReqVO.getUltimateParentCompanyName());
        }
        
        return wrapper;
    }
}