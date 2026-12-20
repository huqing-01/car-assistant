package com.huqing.icu.enums;

import lombok.Getter;

/**
 * @Description 汽油类型枚举
 * @Author huqing
 * @Date 2026/9/14 10:20
 **/
@Getter
public enum CarFuelTypeEnum {

    GASOLINE_92("92#", "92号汽油"),

    GASOLINE_95("95#", "95号汽油"),

    GASOLINE_98("98#", "98号汽油"),
    ;

    private String code;

    private String msg;

    CarFuelTypeEnum(String code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    public static CarFuelTypeEnum of(String code) {
        for (CarFuelTypeEnum postTypeEnum : values()) {
            if (postTypeEnum.code.equals(code)) {
                return postTypeEnum;
            }
        }
        return null;
    }
}
