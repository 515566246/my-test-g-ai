package com.green.cloud.ai.infrastructure.configuration;

import com.green.cloud.framework.web.core.web.config.WebProperties;
import com.green.cloud.framework.web.core.web.core.filter.ApiRequestFilter;
import org.springframework.context.annotation.Configuration;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@Configuration
public class Config extends ApiRequestFilter {
    public Config(WebProperties webProperties) {
        super(webProperties);
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return false;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        filterChain.doFilter(request, response);
    }
}
