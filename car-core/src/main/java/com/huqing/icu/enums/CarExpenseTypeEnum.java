package com.huqing.icu.enums;

import lombok.Getter;

/**
 * @Description 汽车消费类型枚举
 * @Author huqing
 * @Date 2026/12/17 22:35
 **/
@Getter
public enum CarExpenseTypeEnum {

    CHARGE("charge", "充电费"),

    FUEL("fuel", "加油费"),

    PARKING("parking", "停车费"),

    HIGHWAY("highway", "高速费"),

    WASH("wash", "洗车费"),

    MAINTENANCE("maintenance", "保养费"),

    INSURANCE("insurance", "保险费"),

    REPAIR("repair", "维修费"),

    VIOLATION_FINE("violation_fine", "违章罚款"),

    MODIFICATION_PARTS("modification_parts", "改装配件"),

    OTHER("other", "其它"),
    ;

    private String code;

    private String msg;

    CarExpenseTypeEnum(String code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    public static CarExpenseTypeEnum of(String code) {
        for (CarExpenseTypeEnum postTypeEnum : values()) {
            if (postTypeEnum.code.equals(code)) {
                return postTypeEnum;
            }
        }
        return null;
    }

    public static String getMsgByCode(String code) {
        for (CarExpenseTypeEnum postTypeEnum : values()) {
            if (postTypeEnum.code.equals(code)) {
                return postTypeEnum.getMsg();
            }
        }
        return null;
    }
}
