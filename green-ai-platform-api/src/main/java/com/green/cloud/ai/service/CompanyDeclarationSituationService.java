package com.green.cloud.ai.service;

import com.green.cloud.ai.api.dto.req.DeclarationSituationAddReqDTO;
import com.green.cloud.ai.api.dto.req.DeclarationSituationUpdateReqDTO;
import com.green.cloud.ai.api.dto.req.DeclarationSituationPageReqVO;
import com.green.cloud.ai.api.dto.resp.DeclarationSituationVO;
import com.green.cloud.ai.api.dto.resp.DeclarationYearSummaryRespDTO;
import com.green.cloud.framework.common.pojo.PageResult;

import java.util.List;

/**
 * <p>
 * 申报情况表 服务接口
 * </p>
 *
 * @author glei
 */
public interface CompanyDeclarationSituationService {

    /**
     * 新增申报情况
     */
    Long saveDeclarationSituation(DeclarationSituationAddReqDTO addReqDTO);

    /**
     * 更新申报情况
     */
    Boolean updateDeclarationSituationById(DeclarationSituationUpdateReqDTO updateReqDTO);

    /**
     * 根据ID删除申报情况
     */
    Boolean deleteById(Long id);

    /**
     * 根据企业ID删除所有申报情况
     */
    Boolean deleteByCompanyId(Long companyId);

    /**
     * 根据ID获取申报情况详情
     */
    DeclarationSituationVO getDeclarationSituationById(Long id);

    /**
     * 根据企业ID获取申报情况列表
     */
    List<DeclarationSituationVO> getListByCompanyId(Long companyId);

    /**
     * 根据企业ID和申报级别获取申报情况列表
     */
    List<DeclarationSituationVO> getListByCompanyIdAndLevel(Long companyId, String level);

    /**
     * 分页查询申报情况
     */
    PageResult<DeclarationSituationVO> getDeclarationSituationPage(DeclarationSituationPageReqVO pageReqVO);

    /**
     * 批量保存申报情况
     */
    List<Long> batchSaveDeclarationSituation(List<DeclarationSituationAddReqDTO> addReqDTOList);

    /**
     * 获取企业某级别下所有申报年份
     */
    List<Integer> getYearsByCompanyIdAndLevel(Long companyId, String level);

    /**
     * 按年份汇总申报情况
     */
    List<DeclarationYearSummaryRespDTO> summaryByYear(Long companyId, String level);
}