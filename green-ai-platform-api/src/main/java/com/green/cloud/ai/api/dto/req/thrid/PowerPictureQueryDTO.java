package com.green.cloud.ai.api.dto.req.thrid;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class PowerPictureQueryDTO  {

    /** 用户ID */
    @NotBlank(message = "用户ID不能为空")
    private String userId;

    /** 页码（字符串类型） */
    @NotBlank(message = "页码不能为空")
    private String pageNo;

    /** 每页条数（字符串类型） */
    @NotBlank(message = "每页条数不能为空")
    private String pageSize;
}