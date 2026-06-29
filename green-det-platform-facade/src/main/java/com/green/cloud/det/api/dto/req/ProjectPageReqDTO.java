package com.green.cloud.det.api.dto.req;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.green.cloud.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

/**
 * 项目分页请求DTO
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "项目分页请求")
public class ProjectPageReqDTO extends PageParam {

    @Schema(description = "项目名称")
    private String projectName;

    @Schema(description = "省份")
    private String province;

    @Schema(description = "城市")
    private String city;

    @Schema(description = "区县")
    private String district;

    @Schema(description = "项目状态")
    private String status;

    @Schema(description = "项目负责人用户ID")
    private Long managerId;

    @Schema(description = "项目负责人姓名")
    private String managerName;

    @Schema(description = "创建时间开始")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTimeStart;

    @Schema(description = "创建时间结束")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTimeEnd;

}
