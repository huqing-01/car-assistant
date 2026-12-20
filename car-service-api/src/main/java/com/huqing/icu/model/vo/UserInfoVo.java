package com.huqing.icu.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @Description 当前登录用户信息返回类
 * @Author huqing
 * @Date 2026/12/17 23:15
 **/
@Schema(name = "UserInfoVo", description = "当前登录用户信息返回类")
@Data
public class UserInfoVo {

    @Schema(name = "userId", description = "用户ID")
    private Long userId;

    @Schema(name = "nickname", description = "昵称")
    private String nickname;

    @Schema(name = "avatarUrl", description = "头像地址")
    private String avatarUrl;
}
