package com.huqing.icu.enums;

import lombok.Getter;

/**
 * @Description 汽车充电类型枚举
 * @Author huqing
 * @Date 2026/6/20 15:49
 **/
@Getter
public enum CarChargeTypeEnum {

    QUICK_CHARGE("quick_charge", "快充"),

    SLOW_CHARGE("slow_charge", "慢充"),

    HOME_CHARGE("home_charge", "家充"),

    FLASH_CHARGE("flash_charge", "闪充"),

    BATTERY_SWAP("battery_swap", "换电"),
    ;

    private String code;

    private String msg;

    CarChargeTypeEnum(String code, String msg) {
        this.code = code;
        this.msg = msg;
    }
}
