package com.green.cloud.det.api.dto.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 项目查询选项请求DTO
 */
@Data
@Schema(description = "项目查询选项请求")
public class ProjectQueryOptionsReqDTO {

    /**
     * 是否需要项目状态列表
     */
    @Schema(description = "是否需要项目状态列表", defaultValue = "true")
    private Boolean needStatusList = true;
    /**
     * 是否需要项目状态列表
     */
    @Schema(description = "是否需要文件业务类型枚举", defaultValue = "true")
    private Boolean needFileBusinessTypeEnumList = true;

    /**
     * 是否需要负责人列表
     */
    @Schema(description = "是否需要负责人列表", defaultValue = "true")
    private Boolean needManagerList = true;

}