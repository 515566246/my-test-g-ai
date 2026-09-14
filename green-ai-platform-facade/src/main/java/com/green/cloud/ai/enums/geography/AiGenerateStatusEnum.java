
package com.green.cloud.ai.enums.geography;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 文件生成状态枚举
 * 行表生成4态; PENDING 仅用于任务表
 */
@Getter
@AllArgsConstructor
public enum AiGenerateStatusEnum {

    /** 草稿/未生成（仅行表使用） */
    DRAFT("DRAFT", "草稿/未生成"),
    /** 待执行（仅任务表使用） */
    PENDING("PENDING", "待执行"),
    /** 生成中（行表、任务表共用） */
    GENERATING("GENERATING", "生成中"),
    /** 成功（行表、任务表共用） */
    SUCCESS("SUCCESS", "成功"),
    /** 失败（行表、任务表共用） */
    FAILED("FAILED", "失败");

    private final String status;
    private final String desc;

    public static AiGenerateStatusEnum of(String status) {
        for (AiGenerateStatusEnum item : values()) {
            if (item.getStatus().equals(status)) {
                return item;
            }
        }
        return null;
    }
}
