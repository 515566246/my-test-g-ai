package com.green.cloud.ai.api.dto.resp;

import com.green.cloud.ai.entity.AiProjectGeologyInfoFile;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 地质资料按板块分组响应（一个板块一个分组，空板块返回空列表）
 */
@Data
public class GeologyInfoGroupRespDTO {

    @ApiModelProperty("板块类别: TERRAIN/WIND/ENVIRONMENT/WATER_CONSERVANCY/VERIFICATION")
    private String dataCategory;

    @ApiModelProperty("板块名称")
    private String dataCategoryDesc;

    @ApiModelProperty("该板块下的条目列表(时间倒序)")
    private List<AiProjectGeologyInfoFile> fileList;
}
