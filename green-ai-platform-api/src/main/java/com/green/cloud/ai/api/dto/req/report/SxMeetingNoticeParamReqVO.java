package com.green.cloud.ai.api.dto.req.report;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.time.LocalDate;

/**
 * 投审会通知 - 参数组装请求 VO
 * <p>
 * 除项目名称来自可研外，其余均来自前端填写/当前用户。
 */
@Data
@Schema(name = "SxMeetingNoticeParamReqVO", description = "投审会通知-参数组装请求")
public class SxMeetingNoticeParamReqVO {

    @Schema(description = "AI项目ID（陕西项目）", required = true, example = "1001")
    @NotNull(message = "AI项目ID不能为空")
    private Long aiProjectId;

    @Schema(description = "可研报告项目ID，用于拉取可研参数（项目名称）", required = true, example = "2001")
    @NotNull(message = "可研报告项目ID不能为空")
    private Long reportProjectId;

    @Schema(description = "会议时间（如：2026年3月30日）", example = "2026年3月30日")
    private String meetingTime;

    @Schema(description = "会议地点（如：西安市高新区XX大厦）", example = "西安市高新区XX大厦")
    private String meetingLocation;

    @Schema(description = "项目所属三级公司简称（待定字段，当前接口返回 null）", example = "陕西新能源公司")
    private String thirdLevelCompany;

    @Schema(description = "参会人员（多个用\"、\"分隔）", example = "张三、李四、王五")
    private String attendees;

    @Schema(description = "生成日期；未填则默认当前日期", example = "2026-03-30")
    private LocalDate generateDate;
}