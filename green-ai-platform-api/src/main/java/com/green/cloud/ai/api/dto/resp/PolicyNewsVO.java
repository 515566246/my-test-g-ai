package com.green.cloud.ai.api.dto.resp;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 政策新闻VO
 */
@Data
@Schema(name = "PolicyNewsVO", description = "政策新闻响应")
public class PolicyNewsVO {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "分类标签：集团/省/市…")
    private String sourceTag;

    @Schema(description = "新闻标题")
    private String title;

    @Schema(description = "原文链接")
    private String contentUrl;

    @Schema(description = "发布日期")
    private LocalDate publishDate;

    @Schema(description = "同步时间")
    private LocalDateTime syncTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
