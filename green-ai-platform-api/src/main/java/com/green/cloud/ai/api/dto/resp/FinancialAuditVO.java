package com.green.cloud.ai.api.dto.resp;

import com.green.cloud.ai.api.dto.resp.FileRespDTO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
@ApiModel("财务审计信息响应VO")
public class FinancialAuditVO {

    @ApiModelProperty("主键ID")
    private Long id;

    @ApiModelProperty("企业ID")
    private Long companyId;

    @ApiModelProperty("财务年份")
    private Integer financialYear;

    @ApiModelProperty("审计公司")
    private String auditFirm;

    @ApiModelProperty("审计批号")
    private String auditBatchNo;

    @ApiModelProperty("审计材料文件列表")
    private List<FileRespDTO> fileList;
}