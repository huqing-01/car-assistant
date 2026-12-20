package com.huqing.icu.controller;

import com.huqing.common.enums.BusinessResponseCodeEnum;
import com.huqing.common.exceptions.BusinessException;
import jakarta.servlet.http.HttpServletRequest;

/**
 * @Description Controller 基类：统一从请求属性中获取登录用户ID（由 AuthInterceptor 解析 token 后写入）
 * @Author huqing
 * @Date 2026/12/18 09:30
 **/
public abstract class BaseController {

    /**
     * 登录用户ID在 HttpServletRequest 中的属性名，AuthInterceptor 写入，BaseController 读取
     */
    public static final String USER_ID_ATTRIBUTE = "userId";

    /**
     * 获取当前登录用户ID，未登录时返回 null
     *
     * @param request 当前请求
     * @return 当前登录用户ID，可能为 null
     */
    protected Long getUserId(HttpServletRequest request) {
        Object userId = request.getAttribute(USER_ID_ATTRIBUTE);
        if (userId == null) {
            return null;
        }
        if (userId instanceof Long) {
            return (Long) userId;
        }
        return Long.valueOf(String.valueOf(userId));
    }

    /**
     * 获取当前登录用户ID，未登录时抛出业务异常
     *
     * @param request 当前请求
     * @return 当前登录用户ID
     */
    protected Long checkAndGetUserId(HttpServletRequest request) {
        Long userId = getUserId(request);
        if (userId == null) {
            throw new BusinessException(BusinessResponseCodeEnum.USER_NOT_LOGIN.getCode(), "请先登录");
        }
        return userId;
    }
}
