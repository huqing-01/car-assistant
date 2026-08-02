package com.huqing.common.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @Description 用户所使用的设备dto
 * @Author huqing
 * @Date 2026/6/29 20:27
 **/
@Data
public class LogPlatformDto {

    @Schema(description = "来源，app、wxMiniProgram表示微信小程序、dyMiniProgram表示抖音小程序")
    private String origin;

    @Schema(description = "设备名称，android、ios、 windows代表官网")
    private String osName;

    private String udid;
    private String unisdkDeviceId;
    private String macAddr;

    @Schema(description = "固定为netease")
    private String appChannel;

    @Schema(description = "app版本号，比如ios、安卓的版本号，注意是ios、安卓这个app的版本号，不是操作系统的版本号")
    private String appVersion;
}
