package com.huqing.icu.interceptor;

import com.huqing.common.dto.LogPlatformDto;
import com.huqing.common.utils.HeaderUtil;
import com.huqing.icu.config.LogPlatformInfoHolder;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

/**
 * @Description 用于拦截APP（包括原生和APP内部的H5）用户请求，获取用户的设备信息，存到 ThreadLocal 中
 * 光是写了拦截器没有，还需要将拦截器注册到 Spring 容器中
 * @Author huqing
 * @Date 2026/6/29 20:58
 **/
public class AppUserInterceptor implements HandlerInterceptor {

    private static final Logger log = LoggerFactory.getLogger(AppUserInterceptor.class);

    // private static final String APP_USER_TOKEN_PREFIX = CachePrefixConstants.UserPrefix.APP_USER_TOKEN_PREFIX;

    @Override
    public void postHandle(HttpServletRequest request, HttpServletResponse response, Object handler,
                           ModelAndView modelAndView) throws Exception {
    }

    /**
     * 调用完 controller 后，删除 ThreadLocal 中的信息
     *
     * @param request
     * @param response
     * @param handler
     * @param ex
     * @throws Exception
     */
    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex)
            throws Exception {
        LogPlatformInfoHolder.remove();
    }

    /**
     * 调用 Controller 之前，拦截请求，获取设备信息，存到 ThreadLocal 中
     *
     * @param request
     * @param response
     * @param handler
     * @return
     * @throws Exception
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        // 获取用户登录信息
        //logger.info("app url: " + request.getRequestURL() + "?" + request.getQueryString());

        /*String sessionId = CustomWebUtils.getSessionId(request);
        if (StringUtils.isBlank(sessionId)) {
            return true;
        }*/

        LogPlatformDto logPlatformDto = HeaderUtil.getHeaderClientInfo(request);
        LogPlatformInfoHolder.setLogPlatformInfo(logPlatformDto);

        /*UserLoginDto userLoginDto = UserLoginUtils.getUerLoginDtoBySessionId(sessionId);
        if (userLoginDto == null) {
            request.setAttribute("userId", null);
            return true;
        }

        Long userId = queryUserId(sessionId);
        if (userId == null) {
            logger.error("app sessionId: " + sessionId + "获取置换userId失败");
            request.setAttribute("userId", null);
            return true;
        }

//		logger.warn("app userId: " + userId);
        request.setAttribute("userId", userId);
        request.setAttribute("account", userLoginDto.getAccount());
        request.setAttribute("ssn", userLoginDto.getSsn());*/
        return true;
    }

    /*private Long queryUserId(String sessionId) {
        if (StringUtils.isBlank(sessionId)) {
            return null;
        }
        Redis redis = SpringBootApplicationContextUtils.getBean(Redis.class);
        String key = APP_USER_TOKEN_PREFIX + CodecUtils.hexMD5(sessionId);
        String userId = redis.get(key);
        if (StringUtils.isBlank(userId)) {
            return null;
        }
        // 如果用户的登录标志位消失，直接设置空
        String loginMarkKey = CachePrefixConstants.UserPrefix.USER_LOGIN_MARK_PREFIX + userId;
        if (StringUtils.isEmpty(redis.get(loginMarkKey))) {
            return null;
        }
        return Long.valueOf(userId);
    }*/
}
