package com.green.cloud.ai.infrastructure.configuration;

import com.green.cloud.ai.ApiConstants;
import com.green.cloud.framework.security.config.AuthorizeRequestsCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.ExpressionUrlAuthorizationConfigurer;

/**
 * 模块的 Security 配置
 */
@Configuration(proxyBeanMethods = false, value = "detSecurityConfiguration")
public class SecurityConfiguration {

    @Bean("detAuthorizeRequestsCustomizer")
    public AuthorizeRequestsCustomizer authorizeRequestsCustomizer() {
        return new AuthorizeRequestsCustomizer() {
            @Override
            public void customize(ExpressionUrlAuthorizationConfigurer<HttpSecurity>.ExpressionInterceptUrlRegistry registry) {
                registry.antMatchers("/swagger-ui.html").anonymous()
                        .antMatchers("/swagger-resources/**").anonymous()
                        .antMatchers("/webjars/**").anonymous()
                        .antMatchers("/*/api-docs").anonymous()
                        .antMatchers("/v3/api-docs/**").permitAll()
                        .antMatchers("/swagger-ui.html").permitAll();
                registry.antMatchers("/druid/**").anonymous();
                registry.antMatchers("/actuator").anonymous()
                        .antMatchers("/actuator/**").anonymous();
                                registry.antMatchers("/api/calculationTask" + "/**").permitAll();
                registry.antMatchers(ApiConstants.PREFIX + "/**").permitAll();
                registry.antMatchers("/ai/ai-project/report/parse/callback").permitAll();
                registry.antMatchers("/api/zw/**").permitAll();
            }
        };
    }


}
