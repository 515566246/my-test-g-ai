package com.green.cloud.ai.api.dto.req.thrid;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.util.List;

/**
 * 获取最大编码 - 请求入参
 * PUT /api/platform-lc-engine/lc_data/code/max
 */
@Data
public class MaxCodeQueryDTO {

    /** 特征值列表（注意：允许含空串 ""） */
    private List<String> eigenList;

    /** 字段名 */
    @NotBlank(message = "表单名不能为空")
    private String fieldName;

    /** 表 ID（19 位长数字字符串，必须用 String） */
    @NotBlank(message = "表 ID 不能为空")
    private String tbId;
}