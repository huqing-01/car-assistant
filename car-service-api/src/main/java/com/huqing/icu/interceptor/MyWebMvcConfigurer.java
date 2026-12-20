package com.huqing.icu.interceptor;

import com.huqing.icu.util.UserTokenManager;
import jakarta.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * @Description 这个类用于注册拦截器
 * @Author huqing
 * @Date 2026/6/29 21:54
 **/
@Configuration
public class MyWebMvcConfigurer implements WebMvcConfigurer {

    private static final Logger log = LoggerFactory.getLogger(MyWebMvcConfigurer.class);

    @Resource
    private UserTokenManager userTokenManager;

    /**
     * 头像本地存储目录（与 FileUploadController 保持一致）
     */
    @Value("${app.upload.avatar-dir:./uploads/avatar}")
    private String avatarDir;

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

        // 客户端接口统一校验登录token，登录接口与字典配置接口放行
        registry.addInterceptor(new AuthInterceptor(userTokenManager))
                .addPathPatterns("/api/**")
                .excludePathPatterns(
                        "/api/user/login",
                        "/api/biz_dict_item/**"
                );
    }

    /**
     * 静态资源映射：/uploads/avatar/** 直接映射到本地上传目录，无需登录 token 即可访问图片
     *
     * @param registry
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        Path dir = Paths.get(avatarDir).toAbsolutePath().normalize();
        try {
            Files.createDirectories(dir);
        } catch (IOException e) {
            log.warn("创建头像存储目录失败, dir={}", dir, e);
        }
        String location = dir.toUri().toString();
        if (!location.endsWith("/")) {
            location = location + "/";
        }
        registry.addResourceHandler("/uploads/avatar/**").addResourceLocations(location);
    }
}
