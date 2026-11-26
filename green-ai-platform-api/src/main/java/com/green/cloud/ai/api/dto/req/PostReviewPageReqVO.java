package com.green.cloud.ai.api.dto.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 后评价分页查询请求
 */
@Data
@Schema(name = "PostReviewPageReqVO", description = "后评价分页查询请求")
public class PostReviewPageReqVO {

    @Schema(description = "页码，从1开始")
    private Integer pageNo = 1;

    @Schema(description = "每页条数")
    private Integer pageSize = 10;

    @Schema(description = "风机code")
    private String deviceCode;
}
