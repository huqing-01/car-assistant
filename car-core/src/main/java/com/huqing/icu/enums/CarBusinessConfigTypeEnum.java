package com.huqing.icu.enums;

import lombok.Getter;

/**
 * @Description 车辆通用业务配置类型枚举
 * @Author huqing
 * @Date 2026/6/20 15:10
 **/
@Getter
public enum CarBusinessConfigTypeEnum {

    MAINTAIN("maintain", "保养项目"),

    CHARGE_PLATFORM("charge_platform", "充电平台"),

    EXPENSE_TYPE("expense_type", "费用类型"),
    ;

    private String code;

    private String msg;

    CarBusinessConfigTypeEnum(String code, String msg) {
        this.code = code;
        this.msg = msg;
    }
}
