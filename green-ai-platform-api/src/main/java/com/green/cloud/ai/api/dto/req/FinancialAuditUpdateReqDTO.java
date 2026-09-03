package com.green.cloud.ai.api.dto.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.List;

@Data
@ApiModel("财务审计信息更新请求DTO")
public class FinancialAuditUpdateReqDTO {

    @NotNull(message = "主键ID不能为空")
    @ApiModelProperty("主键ID")
    private Long id;

    @ApiModelProperty("财务年份")
    private Integer financialYear;

    @ApiModelProperty("审计公司")
    private String auditFirm;

    @ApiModelProperty("审计批号")
    private String auditBatchNo;

    @ApiModelProperty("审计材料文件列表")
    private List<CompanyFileReqDTO> fileList;
}