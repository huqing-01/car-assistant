package com.huqing.common.utils;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.MDC;

import java.util.Map;
import java.util.UUID;

/**
 * @Description MDC工具类，用于链路追踪
 * @Author zhengyh3528
 * @Date 2024/6/14 14:20
 **/
public class MDCTraceUtil {

    private static final String KEY_REQUEST_ID = "request_id";

    /**
     * 获取当前MDC上下文的快照
     * 用于父子线程传值
     */
    public static Map<String, String> getCopyOfContextMap() {
        return MDC.getCopyOfContextMap();
    }

    /**
     * 设置MDC上下文
     */
    public static void setContextMap(Map<String, String> contextMap) {
        MDC.setContextMap(contextMap);
    }

    /**
     * 设置RequestId
     */
    public static void addRequestId(String requestId) {
        MDC.put(KEY_REQUEST_ID, requestId);
    }

    /**
     * 判断RequestId是否存在
     */
    public static boolean existRequestId() {
        return StringUtils.isNotBlank(MDC.get(KEY_REQUEST_ID));
    }

    /**
     * 获取RequestId
     */
    public static String getRequestId() {
        return MDC.get(KEY_REQUEST_ID);
    }

    /**
     * 获取RequestId，如果不存在则创建并设置到MDC中
     */
    public static String getKeyRequestIdElseCreate() {
        String requestId = getRequestId();
        if (StringUtils.isBlank(requestId)) {
            requestId = createRequestId();
            addRequestId(requestId);
        }
        return requestId;
    }

    /**
     * 移除RequestId
     */
    public static void removeRequestId() {
        MDC.remove(KEY_REQUEST_ID);
    }

    /**
     * 生成RequestId
     */
    public static String createRequestId() {
        return UUID.randomUUID().toString().replaceAll("-", "");
    }
}
