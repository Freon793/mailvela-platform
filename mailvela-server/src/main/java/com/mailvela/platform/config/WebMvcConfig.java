package com.mailvela.platform.config;

import com.mailvela.platform.interceptor.AdminAuthInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {
    private final AdminAuthInterceptor adminAuthInterceptor;

    public WebMvcConfig(AdminAuthInterceptor adminAuthInterceptor) {
        this.adminAuthInterceptor = adminAuthInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 员工管理与登录共用 /auth 前缀，仅拦截员工集合及其子路径。
        registry.addInterceptor(adminAuthInterceptor)
                .addPathPatterns("/api/v1/auth/users", "/api/v1/auth/users/**");
    }
}
