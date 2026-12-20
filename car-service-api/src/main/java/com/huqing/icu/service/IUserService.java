package com.huqing.icu.service;

import com.huqing.icu.model.req.UserProfileUpdateReq;
import com.huqing.icu.model.req.WeChatLoginReq;
import com.huqing.icu.model.vo.UserInfoVo;
import com.huqing.icu.model.vo.UserLoginVo;

public interface IUserService {

    UserLoginVo login(WeChatLoginReq loginReq);

    Integer updateProfile(Long userId, UserProfileUpdateReq updateReq);

    UserInfoVo getUserInfo(Long userId);
}
