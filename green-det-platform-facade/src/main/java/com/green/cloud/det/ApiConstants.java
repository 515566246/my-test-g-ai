package com.green.cloud.det;

/**
 * API 相关的枚举
 */
public class ApiConstants {
    public static final String RPC_API_PREFIX = "/rpc-api";

    /**
     * 服务名
     * <p>
     * 注意，需要保证和 spring.application.name 保持一致
     */
    public static final String NAME = "green-det-platform-api";
    public static final String PREFIX = RPC_API_PREFIX + "/det";
    public static final String VERSION = "0.0.1";

}
