package com.huqing.icu.config;

import com.huqing.common.dto.LogPlatformDto;

/**
 * @Description 获取设备信息，存到ThreadLocal中，接口调用完之后，从ThreadLocal中移除设备信息
 * @Author huqing
 * @Date 2026/6/29 20:26
 **/
public class LogPlatformInfoHolder {

    private static final ThreadLocal<LogPlatformDto> logPlatformDtoThreadLocal = new ThreadLocal<>();

    /**
     * 从ThreadLocal中获取设备信息
     *
     * @return
     */
    public static LogPlatformDto getLogPlatformInfo() {
        return logPlatformDtoThreadLocal.get();
    }

    /**
     * 将设备信息存到ThreadLocal中
     *
     * @param webUser
     */
    public static void setLogPlatformInfo(LogPlatformDto webUser) {
        logPlatformDtoThreadLocal.set(webUser);
    }

    /**
     * 从ThreadLocal中移除设备信息
     */
    public static void remove() {
        logPlatformDtoThreadLocal.remove();
    }
}
