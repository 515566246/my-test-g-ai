package com.green.cloud.ai.enums.geography;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 地质资料文件解析状态枚举（地勘/地形类文件调用外部服务解析）
 * 只维护状态，不落解析结果/失败原因（由解析服务侧自行管理）
 */
@Getter
@AllArgsConstructor
public enum GeologyParseStatusEnum {

    UPLOADED("UPLOADED", "待解析"),
    PARSING("PARSING", "解析中"),
    SUCCESS("SUCCESS", "解析成功"),
    FAILED("FAILED", "解析失败");

    private final String status;
    private final String desc;

    public static GeologyParseStatusEnum of(String status) {
        for (GeologyParseStatusEnum item : values()) {
            if (item.getStatus().equals(status)) {
                return item;
            }
        }
        return null;
    }
}
