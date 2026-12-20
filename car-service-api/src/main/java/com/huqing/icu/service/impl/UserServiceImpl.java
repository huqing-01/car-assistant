package com.huqing.icu.service.impl;

import com.huqing.common.enums.BusinessResponseCodeEnum;
import com.huqing.common.enums.DeleteStatusEnum;
import com.huqing.common.enums.OpenStatusEnum;
import com.huqing.common.exceptions.BusinessException;
import com.huqing.common.utils.CopyUtils;
import com.huqing.icu.client.WeChatApiClient;
import com.huqing.icu.mapper.UserMapper;
import com.huqing.icu.model.dto.WeChatSessionDto;
import com.huqing.icu.model.entity.User;
import com.huqing.icu.model.req.UserProfileUpdateReq;
import com.huqing.icu.model.req.WeChatLoginReq;
import com.huqing.icu.model.vo.UserInfoVo;
import com.huqing.icu.model.vo.UserLoginVo;
import com.huqing.icu.service.IUserService;
import com.huqing.icu.util.UserTokenManager;
import jakarta.annotation.Resource;
import org.apache.commons.lang3.StringUtils;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * @Description 小程序用户实现类
 * @Author huqing
 * @Date 2026/12/17 23:15
 **/
@Service
public class UserServiceImpl implements IUserService {

    /**
     * 新用户默认昵称
     */
    private static final String DEFAULT_NICKNAME = "微信用户";

    @Resource
    private UserMapper userMapper;

    @Resource
    private WeChatApiClient weChatApiClient;

    @Resource
    private UserTokenManager userTokenManager;

    /**
     * 微信小程序登录/注册：code 换 openid，openid 不存在则自动注册，存在则直接登录
     *
     * @param loginReq
     * @return
     */
    @Override
    public UserLoginVo login(WeChatLoginReq loginReq) {
        WeChatSessionDto session = weChatApiClient.code2Session(StringUtils.trim(loginReq.getCode()));
        String openid = session.getOpenid();

        User user = userMapper.selectByOpenid(openid);
        boolean isNewUser = false;
        if (user == null) {
            // 首次登录，自动注册
            User newUser = new User();
            newUser.setOpenid(openid);
            newUser.setUnionid(StringUtils.trimToEmpty(session.getUnionid()));
            newUser.setNickname(DEFAULT_NICKNAME);
            newUser.setAvatarUrl("");
            newUser.setStatus(OpenStatusEnum.OPEN.getCode());
            newUser.setIsDeleted(DeleteStatusEnum.NOT_DELETED.getCode());
            try {
                userMapper.insert(newUser);
                user = newUser;
                isNewUser = true;
            } catch (DuplicateKeyException e) {
                // 同一用户并发首次登录时唯一索引冲突，重新查询即可
                user = userMapper.selectByOpenid(openid);
                if (user == null) {
                    throw new BusinessException(BusinessResponseCodeEnum.SYSTEM_ERROR);
                }
            }
        } else {
            if (OpenStatusEnum.CLOSE.getCode().equals(user.getStatus())) {
                throw new BusinessException(BusinessResponseCodeEnum.OPERATE_INVALID.getCode(), "账号已被禁用，请联系管理员");
            }
            // 之前未保存过 unionid 的，登录时补全
            if (StringUtils.isBlank(user.getUnionid()) && StringUtils.isNotBlank(session.getUnionid())) {
                user.setUnionid(session.getUnionid());
                // 置空后交给数据库的 ON UPDATE CURRENT_TIMESTAMP 自动刷新修改时间
                user.setUpdateTime(null);
                userMapper.updateById(user);
            }
        }

        String token = userTokenManager.createToken(user.getId());

        UserLoginVo result = CopyUtils.copy(user, UserLoginVo.class);
        result.setUserId(user.getId());
        result.setToken(token);
        result.setIsNewUser(isNewUser);
        return result;
    }

    /**
     * 完善或修改指定用户的昵称、头像
     *
     * @param userId    当前登录用户ID
     * @param updateReq
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Integer updateProfile(Long userId, UserProfileUpdateReq updateReq) {
        // 昵称、头像均选填，但至少填写一项
        String nickname = StringUtils.trimToNull(updateReq.getNickname());
        String avatarUrl = StringUtils.trimToNull(updateReq.getAvatarUrl());
        if (nickname == null && avatarUrl == null) {
            throw new BusinessException(BusinessResponseCodeEnum.PARAMETER_INVALID.getCode(), "昵称和头像不能同时为空");
        }

        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(BusinessResponseCodeEnum.USER_NOT_EXIST);
        }
        if (nickname != null) {
            user.setNickname(nickname);
        }
        if (avatarUrl != null) {
            user.setAvatarUrl(avatarUrl);
        }
        // 置空后交给数据库的 ON UPDATE CURRENT_TIMESTAMP 自动刷新修改时间
        user.setUpdateTime(null);
        userMapper.updateById(user);
        return 1;
    }

    /**
     * 查询指定用户信息
     *
     * @param userId 当前登录用户ID
     * @return
     */
    @Override
    public UserInfoVo getUserInfo(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(BusinessResponseCodeEnum.USER_NOT_EXIST);
        }
        UserInfoVo result = CopyUtils.copy(user, UserInfoVo.class);
        result.setUserId(user.getId());
        return result;
    }
}
