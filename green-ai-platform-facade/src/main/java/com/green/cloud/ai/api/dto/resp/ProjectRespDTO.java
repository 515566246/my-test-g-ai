package com.green.cloud.ai.api.dto.resp;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 项目响应DTO
 */
@Data
@Schema(description = "项目响应")
public class ProjectRespDTO {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "项目对应服务器的文件夹地址")
    private String projectLocalPath;

    @Schema(description = "项目编号")
    private String projectCode;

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
    private LocalDate startDate;

    @Schema(description = "施工截止日期")
    private LocalDate endDate;

    @Schema(description = "项目负责人用户ID")
    private Long managerId;

    @Schema(description = "项目负责人姓名")
    private String managerName;

    @Schema(description = "项目负责人手机号")
    private String managerPhone;

    @Schema(description = "项目状态")
    private String status;

    @Schema(description = "项目状态描述")
    private String statusDesc;

    @Schema(description = "当前状态开始日期")
    private LocalDate statusStartDate;

    @Schema(description = "施工进度百分比")
    private BigDecimal progress;

    @Schema(description = "项目简介")
    private String description;

    @Schema(description = "场区内容")
    private String areaContent;

    @Schema(description = "风机点位内容")
    private String fjContent;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;

    // 以下是用于列表展示的扩展字段
    @Schema(description = "位置（省份、市、区县拼接）")
    private String location;

    @Schema(description = "施工周期（格式：yyyy/MM/dd-yyyy/MM/dd）")
    private String constructionPeriod;

    @Schema(description = "格式化创建时间（格式：yyyy/MM/dd HH:mm）")
    private String formattedCreateTime;

    @Schema(description = "项目文件列表")
    private List<com.green.cloud.ai.api.dto.resp.ProjectFileRespDTO> fileList;

}
