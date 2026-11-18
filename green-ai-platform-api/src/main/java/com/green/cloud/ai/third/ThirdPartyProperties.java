package com.green.cloud.ai.third;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 三方接口统一配置（对应 yaml 中 third.party.*）
 */
@Data
@Component
@ConfigurationProperties(prefix = "third.party")
public class ThirdPartyProperties {
    /** 平台服务地址（公共前缀，供占位符引用） */
    private Platform platform = new Platform();


    /** 用户相关接口配置 */
    private User user = new User();

    /** 部门相关接口配置 */
    private Dept dept = new Dept();

    /** 登录相关配置 */
    private Login login = new Login();

    /** 三方测试账号 */
    private String account;

    /** 三方测试密码 */
    private String password;

    /** 三方用户ID */
    private Long userId;

    @Data
    public static class Platform {
        /** 平台服务 host，如 http://172.17.17.155:8000 */
        private String host;
        /** 平台 contextPath，如 /api/platform-boot */
        private String contextPath;
    }

    @Data
    public static class User {
        /** 最大码值接口地址（完整地址，结尾不带 /） */
        private String totalUrlOne;
        /** 最大码值接口地址（完整地址，结尾不带 /） */
        private String totalUrlTwo;
    }

    @Data
    public static class Dept {
        /** 最大码值接口地址（完整地址，结尾不带 /） */
        private String maxCodeUrl;


    }

    @Data
    public static class Login {
        /** 登录接口地址 */
        private String url;
    }
}