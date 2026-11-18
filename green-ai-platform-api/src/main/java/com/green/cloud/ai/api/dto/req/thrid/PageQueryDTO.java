package com.green.cloud.ai.api.dto.req.thrid;

import lombok.Data;

/**
 * 前端分页查询入参
 */
@Data
public class PageQueryDTO {
    private Integer current = 1;
    private Integer size = 10;
}