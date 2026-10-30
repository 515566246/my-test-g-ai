package com.green.cloud.ai.service;

import com.green.cloud.ai.api.dto.req.BasicInfoAddReqDTO;
import com.green.cloud.ai.api.dto.req.BasicInfoUpdateReqDTO;
import com.green.cloud.ai.api.dto.req.CompanyBasicInfoPageReqVO;
import com.green.cloud.ai.api.dto.req.CompanyBasicInfoVO;
import com.green.cloud.framework.common.pojo.PageResult;


/**
 * <p>
 * 企业基本信息表 服务类
 * </p>
 *
 * @author glei
 */
public interface CompanyBasicInfoService {

    CompanyBasicInfoVO getByCompanyId(Long companyId);

    PageResult<CompanyBasicInfoVO> getCompanyBasicInfoPage(CompanyBasicInfoPageReqVO pageReqVO);

    Long saveBasicInfo(BasicInfoAddReqDTO createReqDTO);

    Boolean updateBasicInfoById(BasicInfoUpdateReqDTO updateReqDTO);

    Boolean deleteById(Long id);

    Boolean deleteByCompanyId(Long companyId);

    CompanyBasicInfoVO getCompanyBasicInfoById(Long id);

}