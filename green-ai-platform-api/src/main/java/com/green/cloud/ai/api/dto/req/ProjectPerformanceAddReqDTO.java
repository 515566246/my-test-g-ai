package com.green.cloud.ai.api.dto.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
@ApiModel("项目业绩新增请求DTO")
public class ProjectPerformanceAddReqDTO {

    @NotNull(message = "企业ID不能为空")
    @ApiModelProperty("企业ID")
    private Long companyId;

    @NotBlank(message = "项目名称不能为空")
    @ApiModelProperty("项目名称")
    private String projectName;

    @ApiModelProperty("类型")
    private String projectType;

    @ApiModelProperty("装机容量(万kW)")
    private BigDecimal installedCapacity;

    @ApiModelProperty("装机容量单位")
    private String installedCapacityUnit;

    @ApiModelProperty("电力业务许可证编号")
    private String electricityBusinessLicenseNo;

    @ApiModelProperty("并网协议编号")
    private String gridConnectionAgreementNo;

    @ApiModelProperty("购售合同编号")
    private String purchaseSalesContractNo;

    @ApiModelProperty("项目所在地")
    private String projectLocation;

    @ApiModelProperty("投产/运营日期")
    private LocalDate operationDate;

    @ApiModelProperty("关联文件列表")
    private List<CompanyFileReqDTO> fileList;
}