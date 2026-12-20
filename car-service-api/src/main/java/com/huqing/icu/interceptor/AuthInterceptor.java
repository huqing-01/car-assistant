package com.huqing.icu.interceptor;

import com.huqing.common.enums.BusinessResponseCodeEnum;
import com.huqing.common.exceptions.BusinessException;
import com.huqing.icu.controller.BaseController;
import com.huqing.icu.util.UserTokenManager;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.commons.lang3.StringUtils;
import org.springframework.http.HttpHeaders;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * @Description 登录鉴权拦截器：解析请求头中的 token，校验通过后把 userId 写入请求属性，供 Controller 通过 BaseController 读取
 * @Author huqing
 * @Date 2026/12/17 23:15
 **/
public class AuthInterceptor implements HandlerInterceptor {

    /**
     * 客户端携带 token 的请求头名称
     */
    public static final String TOKEN_HEADER = "token";

    private static final String BEARER_PREFIX = "Bearer ";

    private final UserTokenManager userTokenManager;

    public AuthInterceptor(UserTokenManager userTokenManager) {
        this.userTokenManager = userTokenManager;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        // 跨域预检请求直接放行
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        String token = resolveToken(request);
        if (StringUtils.isBlank(token)) {
            throw new BusinessException(BusinessResponseCodeEnum.USER_NOT_LOGIN.getCode(), "请先登录");
        }

        Long userId = userTokenManager.getUserId(token);
        if (userId == null) {
            throw new BusinessException(BusinessResponseCodeEnum.USER_NOT_LOGIN.getCode(), "登录已失效，请重新登录");
        }

        // 把登录用户ID写入请求属性，Controller 通过 BaseController#checkAndGetUserId 获取，无需 ThreadLocal 清理
        request.setAttribute(BaseController.USER_ID_ATTRIBUTE, userId);
        // 滑动续期：每次请求重置 token 过期时间
        userTokenManager.renew(token);
        return true;
    }

    /**
     * 从请求头中取 token，支持 token 请求头和 Authorization: Bearer xxx 两种方式
     *
     * @param request
     * @return
     */
    private String resolveToken(HttpServletRequest request) {
        String token = request.getHeader(TOKEN_HEADER);
        if (StringUtils.isNotBlank(token)) {
            return token.trim();
        }
        String authorization = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (StringUtils.isNotBlank(authorization) && authorization.startsWith(BEARER_PREFIX)) {
            return authorization.substring(BEARER_PREFIX.length()).trim();
        }
        return null;
    }
}
