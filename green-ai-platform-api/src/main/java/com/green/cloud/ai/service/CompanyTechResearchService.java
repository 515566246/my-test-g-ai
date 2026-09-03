package com.green.cloud.ai.service;

import com.green.cloud.ai.api.dto.req.TechResearchAddReqDTO;
import com.green.cloud.ai.api.dto.req.TechResearchPageReqVO;
import com.green.cloud.ai.api.dto.req.TechResearchUpdateReqDTO;
import com.green.cloud.ai.api.dto.resp.TechResearchVO;
import com.green.cloud.framework.common.pojo.PageResult;

import java.util.List;

/**
 * <p>
 * 技术能力 服务接口
 * </p>
 *
 * @author glei
 */
public interface CompanyTechResearchService {

    /**
     * 新增技术能力
     */
    Long saveTechResearch(TechResearchAddReqDTO addReqDTO);

    /**
     * 更新技术能力
     */
    Boolean updateTechResearchById(TechResearchUpdateReqDTO updateReqDTO);

    /**
     * 根据ID删除技术能力
     */
    Boolean deleteById(Long id);

    /**
     * 根据企业ID删除所有技术能力
     */
    Boolean deleteByCompanyId(Long companyId);

    /**
     * 根据ID获取技术能力详情
     */
    TechResearchVO getTechResearchById(Long id);

    /**
     * 根据企业ID获取技术能力列表
     */
    List<TechResearchVO> getListByCompanyId(Long companyId);

    /**
     * 分页查询技术能力
     */
    PageResult<TechResearchVO> getTechResearchPage(TechResearchPageReqVO pageReqVO);

    /**
     * 批量保存技术能力
     */
    List<Long> batchSaveTechResearch(List<TechResearchAddReqDTO> addReqDTOList);
}