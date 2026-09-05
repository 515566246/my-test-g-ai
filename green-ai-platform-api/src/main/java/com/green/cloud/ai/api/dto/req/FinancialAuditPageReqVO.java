package com.green.cloud.ai.api.dto.req;

import com.green.cloud.framework.common.pojo.PageParam;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotNull;

@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel("财务审计信息分页查询请求DTO")
public class FinancialAuditPageReqVO extends PageParam {

    @ApiModelProperty("企业ID")
    @NotNull(message = "企业ID不能为空")
    private Long companyId;

    @ApiModelProperty("财务年份")
    private Integer financialYear;

    @ApiModelProperty("审计公司（模糊查询）")
    private String auditFirm;

    @ApiModelProperty("审计批号（模糊查询）")
    private String auditBatchNo;
}