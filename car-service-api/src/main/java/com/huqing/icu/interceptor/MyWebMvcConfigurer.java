package com.huqing.icu.interceptor;

import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * @Description 这个类用于注册拦截器
 * @Author huqing
 * @Date 2026/6/29 21:54
 **/
public class MyWebMvcConfigurer implements WebMvcConfigurer {

    /**
     * 添加拦截器
     *
     * @param registry
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new AppUserInterceptor())
                // 所以接口都要拦截
                .addPathPatterns("/**");
    }
}
