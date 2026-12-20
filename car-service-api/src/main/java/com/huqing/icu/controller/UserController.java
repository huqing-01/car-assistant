package com.huqing.icu.controller;

import com.huqing.common.utils.R;
import com.huqing.icu.model.req.UserProfileUpdateReq;
import com.huqing.icu.model.req.WeChatLoginReq;
import com.huqing.icu.model.vo.UserInfoVo;
import com.huqing.icu.model.vo.UserLoginVo;
import com.huqing.icu.service.IUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Description 小程序用户接口
 * @Author huqing
 * @Date 2026/12/17 23:15
 **/
@Tag(name = "用户接口")
@RestController
@RequestMapping("/api/user")
public class UserController extends BaseController {

    @Autowired
    private IUserService iUserService;

    @Operation(summary = "微信小程序登录/注册（code换openid，不存在自动注册），无需token")
    @PostMapping(value = "/login", produces = "application/json")
    public R<UserLoginVo> login(@Valid @RequestBody WeChatLoginReq loginReq) {
        return R.ok(iUserService.login(loginReq));
    }

    @Operation(summary = "完善当前用户昵称头像（需token）")
    @PostMapping(value = "/update_profile", produces = "application/json")
    public R<Integer> updateProfile(HttpServletRequest request, @Valid @RequestBody UserProfileUpdateReq updateReq) {
        Long userId = checkAndGetUserId(request);
        return R.ok(iUserService.updateProfile(userId, updateReq));
    }

    @Operation(summary = "查询当前登录用户信息（需token）")
    @GetMapping(value = "/info", produces = "application/json")
    public R<UserInfoVo> getUserInfo(HttpServletRequest request) {
        return R.ok(iUserService.getUserInfo(checkAndGetUserId(request)));
    }
}
