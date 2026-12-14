package com.bit235huhao.wikiapp.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // Redirect anonymous users before trying to validate an admin form.
        registry.addInterceptor(new AdminInterceptor()).addPathPatterns("/admin", "/admin/**");
        registry.addInterceptor(new FormTokenInterceptor())
                .excludePathPatterns("/css/**", "/images/**", "/js/**", "/favicon.ico");
    }
}
