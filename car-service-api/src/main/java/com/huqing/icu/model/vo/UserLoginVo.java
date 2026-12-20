package com.huqing.icu.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @Description 微信小程序登录返回类
 * @Author huqing
 * @Date 2026/12/17 23:15
 **/
@Schema(name = "UserLoginVo", description = "微信小程序登录返回类")
@Data
public class UserLoginVo {

    @Schema(name = "token", description = "登录token，后续请求放到请求头token中")
    private String token;

    @Schema(name = "userId", description = "用户ID")
    private Long userId;

    @Schema(name = "nickname", description = "昵称")
    private String nickname;

    @Schema(name = "avatarUrl", description = "头像地址")
    private String avatarUrl;

    @Schema(name = "isNewUser", description = "是否本次新注册的用户，true-是 false-否")
    private Boolean isNewUser;
}
