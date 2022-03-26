package com.cgzd.domain.account.config;

import com.cgzd.domain.account.controller.interceptor.ControllerHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * @author wangnan
 * @create 2022/3/26
 */
@Configuration
public class WebConfig  implements WebMvcConfigurer {

    @Autowired
    private ControllerHandler handler;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(handler);
    }
}
