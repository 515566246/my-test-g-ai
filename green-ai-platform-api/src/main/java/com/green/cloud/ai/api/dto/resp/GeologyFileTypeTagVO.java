package com.green.cloud.ai.api.dto.resp;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 地质资料文件类型标签（供前端展示/选择）
 */
@Data
public class GeologyFileTypeTagVO {

    @ApiModelProperty("标签编码(上传时传这个)")
    private String tag;

    @ApiModelProperty("标签展示名(标签徽章文字)")
    private String desc;

    @ApiModelProperty("所属板块类别")
    private String dataCategory;
}
