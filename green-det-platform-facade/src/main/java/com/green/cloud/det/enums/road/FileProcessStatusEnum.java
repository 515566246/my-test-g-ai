package com.green.cloud.det.enums.road;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 文件处理状态枚举
 */
@Getter
@AllArgsConstructor
public enum FileProcessStatusEnum {
    PENDING_PROCESS(0, "待处理"),
    PROCESSING(1, "处理中"),
    PROCESSED(2, "已处理"),
    PROCESS_FAILED(3, "处理失败");

    private Integer code;
    private String desc;
}
