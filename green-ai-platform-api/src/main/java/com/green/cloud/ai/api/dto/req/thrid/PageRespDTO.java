package com.green.cloud.ai.api.dto.req.thrid;

import lombok.Data;
import java.util.List;

/**
 * 通用分页响应 DTO
 */
@Data
public class PageRespDTO<T> {
    private List<T> records;
    private Long total;
    private Long size;
    private Long current;
    private String orderName;
    private Boolean asc;
    private Object must;
    private Object should;
    private List<Object> orderItems;
    private Object relatedUserId;
    private Object todoUserId;
    private Object ids;
    private Object sharedUserId;
    private Long pages;
}