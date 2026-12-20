package com.huqing.icu.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @Description 微信 jscode2session 接口返回的数据
 * @Author huqing
 * @Date 2026/12/17 23:15
 **/
@Schema(name = "WeChatSessionDto", description = "微信jscode2session接口返回数据")
@Data
public class WeChatSessionDto {

    @Schema(name = "openid", description = "用户在当前小程序的唯一标识")
    private String openid;

    @Schema(name = "unionid", description = "用户在开放平台的唯一标识，可能为空")
    private String unionid;

    @Schema(name = "sessionKey", description = "会话密钥，仅保存在服务端，不下发给客户端")
    private String sessionKey;
}
