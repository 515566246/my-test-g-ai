package com.green.cloud.ai.api.dto.req.report;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 后评价参数项：英文 key + 中文名 + 值。
 */
@Getter
@Setter
@Accessors(chain = true)
@Schema(name = "PostReviewParamItem", description = "后评价参数项")
public class PostReviewParamItem {

    @Schema(description = "参数英文 key", example = "project_name")
    private String key;

    @Schema(description = "参数值")
    private String value;

    @Schema(description = "参数中文名")
    private String title;

    public static PostReviewParamItem of(String key, String title, String value) {
        return new PostReviewParamItem().setKey(key).setTitle(title).setValue(value);
    }
}