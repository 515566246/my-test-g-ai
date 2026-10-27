package com.green.cloud.ai.controller.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;


@Data
public class ShanxiProjectRequestDTO {
    @NotBlank(message = "项目名称不能为空")
    private String projectName;

    @NotBlank(message = "厂区坐标不能为空")
    private String coordinate;          // JSON数组字符串，如 "[{"regionCode":1,"longitude":...,"latitude":...}]"

    @NotBlank(message = "风机点位不能为空")
    private String devicePoints;        // JSON数组字符串，如 "[{"longitude":...,"latitude":...}]"

    @NotBlank(message = "升压站点位不能为空")
    private String boosterStationLocations;        // JSON数组字符串，如 "[{"lng":107.3640352146,"lat":27.0850197106,"isBest":1}]"

    @NotNull(message = "装机容量不能为空")
    private BigDecimal currentProjectCapacity; // 单位：MW

    // 陕西侧项目ID（用于关联，可选）
    private Long aiProjectId;

    // 公司ID（如果不传则使用默认值）
    private Long companyId;

    /** 推荐机型编号（来自 ai_project.recommended_model），非空时写入可研的 preferDeviceCodes */
    private String recommendedModel;
}
