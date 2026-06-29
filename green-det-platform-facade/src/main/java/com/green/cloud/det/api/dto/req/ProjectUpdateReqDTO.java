package com.green.cloud.det.api.dto.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 项目更新请求DTO
 */
@Data
@Schema(description = "项目更新请求")
public class ProjectUpdateReqDTO {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "项目对应服务器的文件夹地址")
    private String projectLocalPath;

    @Schema(description = "项目名称")
    private String projectName;

    @Schema(description = "省份")
    private String province;

    @Schema(description = "城市")
    private String city;

    @Schema(description = "区县")
    private String district;

    @Schema(description = "详细地址")
    private String address;

    @Schema(description = "项目中心点经度")
    private BigDecimal longitude;

    @Schema(description = "项目中心点纬度")
    private BigDecimal latitude;

    @Schema(description = "施工开始日期")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate startDate;

    @Schema(description = "施工截止日期")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate endDate;

    @Schema(description = "项目负责人用户ID")
    private Long managerId;

    @Schema(description = "项目负责人姓名")
    private String managerName;

    @Schema(description = "项目负责人手机号")
    private String managerPhone;

    @Schema(description = "项目状态")
    private String status;

    @Schema(description = "当前状态开始日期")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate statusStartDate;

    @Schema(description = "施工进度百分比")
    private BigDecimal progress;

    @Schema(description = "项目简介")
    private String description;

    @Schema(description = "场区内容")
    private String areaContent;

    @Schema(description = "风机点位内容")
    private String fjContent;

}
