package com.huqing.icu.model.req;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * @Description 微信小程序登录/注册请求类
 * @Author huqing
 * @Date 2026/12/17 23:15
 **/
@Schema(name = "WeChatLoginReq", description = "微信小程序登录/注册请求类")
@Data
public class WeChatLoginReq {

    @NotBlank(message = "微信登录凭证不能为空")
    @Size(max = 128, message = "微信登录凭证长度不能超过128")
    @Schema(name = "code", description = "小程序端 wx.login() 获取的临时登录凭证code")
    private String code;
}
