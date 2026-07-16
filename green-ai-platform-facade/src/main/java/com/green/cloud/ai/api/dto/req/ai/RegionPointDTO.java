package com.green.cloud.ai.api.dto.req.ai;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 场区范围坐标 DTO
 */
@Getter
@Setter
@Accessors(chain = true)
@Schema(description = "场区范围坐标")
public class RegionPointDTO implements java.io.Serializable {

    @Schema(description = "区域编码")
    private Integer regionCode;

    @Schema(description = "经度")
    private String longitude;

    @Schema(description = "纬度")
    private String latitude;
}
