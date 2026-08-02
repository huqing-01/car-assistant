package com.huqing.common.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

/**
 * @Description knife4j 在线文档配置类
 * @Author huqing
 * @Date 2026/6/8 10:23
 **/
@Configuration
public class Knife4jConfig {

    @Value("${spring.application.name}")
    private String applicationName;

    @Bean
    public GroupedOpenApi modelApi() {
        return GroupedOpenApi.builder().group("大模型模块")
                // 扫描的是包名
                .packagesToScan("com.teligen.model.controller")
                .build();
    }

    /*@Bean
    public GroupedOpenApi authApi() {
        return GroupedOpenApi.builder().group("后台模块")
                // 扫描的是包名
                .packagesToScan("com.teligen.controller", "com.teligen.endpoint")
                .build();
    }*/

    @Primary
    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title(applicationName)
                        .description(applicationName + " API文档")
                        .version("v3"));
    }
}