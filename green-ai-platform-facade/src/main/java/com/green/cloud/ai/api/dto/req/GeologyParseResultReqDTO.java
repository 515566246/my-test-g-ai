package com.green.cloud.ai.api.dto.req;

import com.green.cloud.ai.enums.geography.GeologyParseStatusEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 地质资料文件解析结果写回请求（外部解析服务 RPC 回调）
 */
@Data
public class GeologyParseResultReqDTO {

    private Long sxProjectId;

    @ApiModelProperty(value = "解析状态: SUCCESS-解析成功 FAILED-解析失败", required = true)
    @NotBlank(message = "parseStatus不能为空")
    private GeologyParseStatusEnum parseStatus;

    @ApiModelProperty("外部库数据ID(解析成功且外部库已生成数据时传)")
    private Long refLibraryId;
}
