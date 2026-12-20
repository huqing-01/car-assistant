package com.huqing.icu.model.req;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * @Description 完善当前用户昵称头像请求类
 * @Author huqing
 * @Date 2026/12/17 23:15
 **/
@Schema(name = "UserProfileUpdateReq", description = "完善当前用户昵称头像请求类")
@Data
public class UserProfileUpdateReq {

    @Size(max = 64, message = "昵称长度不能超过64")
    @Schema(name = "nickname", description = "昵称，选填，通过小程序头像昵称填写能力获取")
    private String nickname;

    @Size(max = 512, message = "头像地址长度不能超过512")
    @Schema(name = "avatarUrl", description = "头像地址，选填，通过小程序头像昵称填写能力获取")
    private String avatarUrl;
}
