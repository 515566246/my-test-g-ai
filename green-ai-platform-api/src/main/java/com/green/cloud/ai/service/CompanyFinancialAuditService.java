package com.green.cloud.ai.service;

import com.green.cloud.ai.api.dto.req.FinancialAuditAddReqDTO;
import com.green.cloud.ai.api.dto.req.FinancialAuditUpdateReqDTO;
import com.green.cloud.ai.api.dto.req.FinancialAuditPageReqVO;
import com.green.cloud.ai.api.dto.resp.FinancialAuditVO;
import com.green.cloud.framework.common.pojo.PageResult;

import java.util.List;

/**
 * <p>
 * 财务审计信息表 服务接口
 * </p>
 *
 * @author glei
 */
public interface CompanyFinancialAuditService {

    /**
     * 新增财务审计信息
     */
    Long saveFinancialAudit(FinancialAuditAddReqDTO addReqDTO);

    /**
     * 更新财务审计信息
     */
    Boolean updateFinancialAuditById(FinancialAuditUpdateReqDTO updateReqDTO);

    /**
     * 根据ID删除财务审计信息
     */
    Boolean deleteById(Long id);

    /**
     * 根据企业ID删除所有财务审计信息
     */
    Boolean deleteByCompanyId(Long companyId);

    /**
     * 根据ID获取财务审计信息详情
     */
    FinancialAuditVO getFinancialAuditById(Long id);

    /**
     * 根据企业ID获取财务审计信息列表
     */
    List<FinancialAuditVO> getListByCompanyId(Long companyId);

    /**
     * 根据企业ID和财务年份获取财务审计信息
     */
    FinancialAuditVO getByCompanyIdAndYear(Long companyId, Integer financialYear);

    /**
     * 分页查询财务审计信息
     */
    PageResult<FinancialAuditVO> getFinancialAuditPage(FinancialAuditPageReqVO pageReqVO);

    /**
     * 批量保存财务审计信息
     */
    List<Long> batchSaveFinancialAudit(List<FinancialAuditAddReqDTO> addReqDTOList);
}