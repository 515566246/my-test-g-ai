package com.green.cloud.det.api.dto.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 道路纵断高程导入DTO
 */
@Data
@Schema(description = "道路纵断高程导入")
public class RoadProfileElevationImportDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotBlank(message = "道路名称不能为空")
    @Schema(description = "道路名称", required = true)
    private String roadName;

    @Schema(description = "桩号")
    private String stakeNumber;

    @NotBlank(message = "X坐标不能为空")
    @Pattern(regexp = "^\\d{8}\\.\\d+$|^\\d{1,3}\\.\\d+$", message = "X坐标格式错误：应为8位整数(含度带号)如38501606.934，或经纬度十进制如107.2602")
    @Schema(description = "X坐标", required = true)
    private BigDecimal xCoordinate;

    @NotBlank(message = "Y坐标不能为空")
    @Pattern(regexp = "^\\d{7}\\.\\d+$|^\\d{1,3}\\.\\d+$", message = "Y坐标格式错误：应为7位整数如4161551.239，或经纬度十进制如34.5678")
    @Schema(description = "Y坐标", required = true)
    private BigDecimal yCoordinate;

    @NotBlank(message = "设计高程不能为空")
    @Pattern(regexp = "^\\d+(\\.\\d+)?$", message = "设计高程格式错误：应为数字")
    @Schema(description = "设计高程(m)", required = true)
    private BigDecimal designElevation;

}
