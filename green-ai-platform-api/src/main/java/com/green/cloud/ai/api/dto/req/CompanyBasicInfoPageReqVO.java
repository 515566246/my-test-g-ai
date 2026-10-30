package com.green.cloud.ai.api.dto.req;

import com.green.cloud.framework.common.pojo.PageParam;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 企业基本信息分页请求 VO
 */
@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "企业基本信息分页请求 VO")
public class CompanyBasicInfoPageReqVO extends PageParam {

    @ApiModelProperty(value = "企业ID（业务编码）")
    private Long companyId;

    @ApiModelProperty(value = "企业名称（模糊查询）")
    private String enterpriseName;

    @ApiModelProperty(value = "统一社会信用代码")
    private String unifiedSocialCreditCode;

    @ApiModelProperty(value = "法定代表人姓名")
    private String legalRepresentative;

    @ApiModelProperty(value = "注册地址（模糊查询）")
    private String registeredAddress;

    @ApiModelProperty(value = "所属最高级母公司名称（模糊查询）")
    private String ultimateParentCompanyName;
}