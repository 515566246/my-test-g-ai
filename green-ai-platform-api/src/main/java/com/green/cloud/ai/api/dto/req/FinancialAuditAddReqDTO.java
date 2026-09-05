package com.green.cloud.ai.api.dto.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.List;

@Data
@ApiModel("财务审计信息新增请求DTO")
public class FinancialAuditAddReqDTO {

    @NotNull(message = "企业ID不能为空")
    @ApiModelProperty("企业ID")
    private Long companyId;

    @NotNull(message = "财务年份不能为空")
    @ApiModelProperty("财务年份")
    private Integer financialYear;

    @ApiModelProperty("审计公司")
    private String auditFirm;

    @ApiModelProperty("审计批号")
    private String auditBatchNo;

    @ApiModelProperty("审计材料文件列表")
    private List<CompanyFileReqDTO> fileList;
}