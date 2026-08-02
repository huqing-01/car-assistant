package com.huqing.common.enums;

import lombok.Getter;

/**
 * 开关状态枚举
 */
@Getter
public enum OpenStatusEnum {

    CLOSE(0, "关闭"),

    OPEN(1, "开启"),
    ;

    private Integer code;

    private String msg;

    OpenStatusEnum(Integer code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    /**
     * 获取当前状态的相反状态
     *
     * @return 相反状态的枚举
     */
    /**
     * 获取相反的开关状态码
     *
     * @param code 当前状态码
     * @return 相反的状态码
     */
    public static Integer getOppositeCode(Integer code) {
        if (code == null) {
            throw new IllegalArgumentException("状态码不能为空");
        }

        if (code.equals(OPEN.getCode())) {
            return CLOSE.getCode();
        } else {
            return OPEN.getCode();
        }
    }

}
