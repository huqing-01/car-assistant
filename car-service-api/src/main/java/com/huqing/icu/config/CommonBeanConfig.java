package com.huqing.icu.config;

import com.huqing.common.base.handler.GlobalExceptionHandler;
import com.huqing.common.config.CorsConfig;
import com.huqing.common.config.RedisConfig;
import com.huqing.common.config.RestTemplateConfig;
import com.huqing.common.utils.RedisUtils;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

/**
 * @Description 引入 car-common 中需要的公共 Bean（该工程默认只扫描 com.huqing.icu 包）
 * @Author huqing
 * @Date 2026/12/17 23:15
 **/
@Configuration
@Import({RedisConfig.class, RedisUtils.class, RestTemplateConfig.class, GlobalExceptionHandler.class, CorsConfig.class})
public class CommonBeanConfig {
}
