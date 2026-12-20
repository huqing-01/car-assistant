package com.huqing.icu.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * @Description 微信小程序配置，对应 application-dev.yml 中的 wechat.miniapp
 * @Author huqing
 * @Date 2026/12/17 23:15
 **/
@Data
@Component
@ConfigurationProperties(prefix = "wechat.miniapp")
public class WeChatMiniappProperties {

    /**
     * 小程序appId
     */
    private String appid;

    /**
     * 小程序AppSecret，建议通过环境变量注入，不要提交到git
     */
    private String secret;
}
