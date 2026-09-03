package com.green.cloud.ai.api.dto.req.ai;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
@ApiModel("项目核查信息更新 Request VO")
public class AiProjectVerifyUpdateReqVO {

    @ApiModelProperty(value = "项目ID", required = true)
    private Long id;


    @ApiModelProperty(value = "地貌特征")
    private String landformFeature;

    @ApiModelProperty(value = "地垒类型")
    private String horstType;

    @ApiModelProperty(value = "是否涉敏：1-是 0-否")
    private Byte isSensitive;

    @ApiModelProperty(value = "是否核查(0-否 1-是)", required = true)
    private Byte isVerified;

    @ApiModelProperty(value = "核查结论", required = true)
    private String verificationConclusion;

    @ApiModelProperty("核查附件JSON")
    private List<FileInfoDTO> verificationAttachments;
}
