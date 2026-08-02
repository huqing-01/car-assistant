package com.huqing.common.enums;

import lombok.Getter;

/**
 * 删除状态枚举
 */
@Getter
public enum DeleteStatusEnum {

    NOT_DELETED(0, "未删除"),

    DELETED(1, "已删除"),
    ;

    private Integer code;

    private String msg;

    DeleteStatusEnum(Integer code, String msg) {
        this.code = code;
        this.msg = msg;
    }
}
