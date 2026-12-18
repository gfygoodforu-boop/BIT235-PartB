package com.bit235huhao.wikiapp.config;

import com.bit235huhao.wikiapp.service.AuthService;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {
    private static final String[] ADMIN = {"/admin", "/admin/**"};
    private static final String[] EXCLUDED = {"/css/**", "/images/**", "/js/**", "/favicon.ico", "/error"};
    private final AuthService auth;

    public WebConfig(AuthService auth) {
        this.auth = auth;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // Redirect anonymous users before trying to validate an admin form.
        registry.addInterceptor(new AdminInterceptor(auth, true)).addPathPatterns(ADMIN);
        registry.addInterceptor(new AdminInterceptor(auth, false))
                .excludePathPatterns(ADMIN).excludePathPatterns(EXCLUDED);
        registry.addInterceptor(new FormTokenInterceptor()).excludePathPatterns(EXCLUDED);
    }
}
