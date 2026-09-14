package com.green.cloud.ai.api.dto.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;

/**
 * 政策新闻分页查询请求
 */
@Data
@Schema(name = "PolicyNewsPageReqVO", description = "政策新闻查询请求")
public class PolicyNewsPageReqVO {

    @Schema(description = "页码，从1开始")
    private Integer pageNo = 1;

    @Schema(description = "每页条数")
    private Integer pageSize = 10;

    @Schema(description = "分类标签：集团/省/市…")
    private String sourceTag;

    @Schema(description = "标题模糊匹配")
    private String title;

    @Schema(description = "发布日期起（yyyy-MM-dd）")
    private LocalDate publishDateBegin;

    @Schema(description = "发布日期止（yyyy-MM-dd）")
    private LocalDate publishDateEnd;
}
