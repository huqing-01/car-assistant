package com.huqing.common.utils;


import com.huqing.common.dto.LogPlatformDto;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.util.HashMap;
import java.util.Map;

/**
 * @author: xiongpengfei
 * @datetime: 2018/6/16 15:44
 * @description: http header信息解析工具类
 */
public class HeaderUtil {

    //private static Logger logger = Logger.getLogger(HeaderUtil.class);

    private static final Logger LOGGER = Logger.getLogger(HeaderUtil.class);
    private static final String CLIENT_INFO = "\\s*([_a-zA-Z]*)\\s*=\\s*([\\(\\)\\.\\%\\w\\-\\,]*)\\s*";

    // 对应值：
    // origin：写死为 app
    // osName / 实际字段名 os_name：写死为 ios
    // appchannel / 实际字段名 app_channel：来自 UniSDK 的 getAppChannel()；当前配置文件里是 app_store
    // udid：来自 UniSDK 的 getUdid()，启动时写入本地，所以具体值要看运行设备
    // client-info: os_name=ios;origin=app;app_channel=app_store;udid=<UniSDK设备ID>;app_ver=<版本号>;device_model=<机型>;os_ver=<系统版本>

    /**
     * 返回http头中的客户端信息
     *
     * @param request
     * @return
     */
    public static LogPlatformDto getHeaderClientInfo(HttpServletRequest request) {
        LogPlatformDto logPlatformDto = new LogPlatformDto();
        if (request == null) {
            return logPlatformDto;
        }
        String clientInfo = request.getHeader("client-info");
        if ("iOS".equals(clientInfo)) {
            //兼容之前iOS的client-info
            logPlatformDto.setOsName("ios");
            logPlatformDto.setOrigin("app");
            logPlatformDto.setAppChannel("netease");
            return logPlatformDto;
        }
        if ("android".equals(clientInfo)) {
            //兼容之前Android的client-info
            logPlatformDto.setOsName("android");
            logPlatformDto.setOrigin("app");
            logPlatformDto.setAppChannel("netease");
            return logPlatformDto;
        }
        Map<String, String> clientInfoMap = parseClientInfo(clientInfo);

        logPlatformDto.setOsName(clientInfoMap.get("os_name"));
        logPlatformDto.setOrigin(clientInfoMap.get("origin"));
        logPlatformDto.setAppChannel(clientInfoMap.get("app_channel"));
        logPlatformDto.setUdid(clientInfoMap.get("udid"));
        logPlatformDto.setMacAddr(clientInfoMap.get("mac_addr"));
        logPlatformDto.setUnisdkDeviceId(clientInfoMap.get("unisdk_deviceid"));
        logPlatformDto.setAppVersion(clientInfoMap.get("app_ver"));
        return logPlatformDto;
    }

    /**
     * 解析clientInfo的内容
     *
     * @param clientInfo
     * @return
     */
    private static Map<String, String> parseClientInfo(String clientInfo) {
        Map<String, String> map = new HashMap<>();
        if (clientInfo == null) {
            return map;
        }
        String[] infos = clientInfo.split(";");

        for (int i = 0; i < infos.length; i++) {
            String key = RegexUtil.find(CLIENT_INFO, infos[i], 1);
            String value = RegexUtil.find(CLIENT_INFO, infos[i], 2);
            try {
                if (StringUtils.isNotBlank(key) && StringUtils.isNotBlank(value)) {
                    map.put(key, URLDecoder.decode(value, "UTF-8"));
                }
            } catch (UnsupportedEncodingException e) {
                LOGGER.error("url转码出错：" + value, e);
            }
        }
        return map;
    }
}