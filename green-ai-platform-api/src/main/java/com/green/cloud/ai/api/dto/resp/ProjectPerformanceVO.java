package com.green.cloud.ai.api.dto.resp;

import com.green.cloud.ai.api.dto.resp.FileRespDTO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
@ApiModel("项目业绩响应VO")
public class ProjectPerformanceVO {

    @ApiModelProperty("主键ID")
    private Long id;

    @ApiModelProperty("企业ID")
    private Long companyId;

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
    private List<FileRespDTO> fileList;
}