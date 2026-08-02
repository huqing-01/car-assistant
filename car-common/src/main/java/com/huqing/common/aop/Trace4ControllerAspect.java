package com.huqing.common.aop;

import com.alibaba.fastjson2.JSONObject;
import com.huqing.common.base.BasicVo;
import com.huqing.common.utils.MDCTraceUtil;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.commons.lang3.StringUtils;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * @Description 链路追踪的切面类，拦截所有controller，给每个请求加上链路ID
 * @Author huqing
 * @Date 2026/6/8 9:45
 **/
@Aspect
public class Trace4ControllerAspect {

    private static final Logger logger = LoggerFactory.getLogger(Trace4ControllerAspect.class);

    @Pointcut("execution(public * com.teligen.*.controller.*.*(..))")
    public void controllerPointCut() {
    }

    /**
     * 给每个请求加上链路ID
     *
     * @param point
     * @return
     * @throws Throwable
     */
    @Around("controllerPointCut()")
    public Object addTraceLog(ProceedingJoinPoint point) throws Throwable {
        HttpServletRequest httpServletRequest = getCurrentRequest();
        if (httpServletRequest == null) {
            return point.proceed();
        }

        String requestId = null;
        if (StringUtils.equalsAnyIgnoreCase(httpServletRequest.getMethod(), "POST", "PUT")) {
            // 设置request_id
            Object[] args = point.getArgs();
            for (Object arg : args) {
                if (arg instanceof BasicVo baseMission) {
                    // 如果没有请求ID，则手动赋值一个
                    if (StringUtils.isBlank(baseMission.getRequestId())) {
                        baseMission.setRequestId(MDCTraceUtil.createRequestId());
                    }
                    requestId = baseMission.getRequestId();
                    break;
                }
            }
            if (StringUtils.isBlank(requestId)) {
                requestId = MDCTraceUtil.createRequestId();
            }
        } else {
            requestId = MDCTraceUtil.createRequestId();
        }

        // 添加链路ID
        MDCTraceUtil.addRequestId(requestId);
        // 执行被拦截的 controller
        Object result = point.proceed();

        // 给响应结果也设置请求ID
        if (result instanceof BasicVo re) {
            re.setRequestId(requestId);
        } else if (result instanceof JSONObject jo) {
            jo.put("request_id", requestId);
        }
        return result;

    }

    private HttpServletRequest getCurrentRequest() {
        ServletRequestAttributes servletRequestAttributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (servletRequestAttributes != null) {
            return servletRequestAttributes.getRequest();
        }
        return null;
    }

}
