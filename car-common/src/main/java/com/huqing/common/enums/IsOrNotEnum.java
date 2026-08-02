package com.huqing.common.enums;

import lombok.Getter;

/**
 * 是否枚举
 */
@Getter
public enum IsOrNotEnum {

    NOT(0, "否"),

    IS(1, "是"),

    ;

    private Integer code;

    private String msg;

    IsOrNotEnum(Integer code, String msg) {
        this.code = code;
        this.msg = msg;
    }
}
