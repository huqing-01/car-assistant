package com.huqing.icu.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.sql.Timestamp;

/**
 * @Description 汽车消费记录表
 * @Author huqing
 * @Date 2026/9/14 10:15
 **/
@TableName("car_expense_record")
@Data
public class CarExpenseRecord {

    @Schema(name = "id", description = "主键id")
    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(name = "userId", description = "用户ID")
    private Long userId;

    @Schema(name = "carId", description = "汽车ID")
    private Long carId;

    @Schema(name = "date", description = "消费日期")
    private String date;

    @Schema(name = "amount", description = "金额")
    private BigDecimal amount;

    /**
     * @see com.huqing.icu.enums.CarExpenseTypeEnum
     */
    @Schema(name = "type", description = "消费类型 charge-充电费 fuel-加油费 parking-停车费 highway-高速费 wash-洗车费 maintenance-保养费 insurance-保险费 repair-维修费 violation_fine-违章罚款 modification_parts-改装配件 other-其它")
    private String type;

    /**
     * @see com.huqing.icu.enums.CarChargeTypeEnum
     */
    @Schema(name = "chargeType", description = "充电类型 quick_charge-快充 slow_charge-慢充 home_charge-家充 flash_charge-闪充 battery_swap-换电")
    private String chargeType;

    /**
     * @see com.huqing.icu.enums.CarFuelTypeEnum
     */
    @Schema(name = "fuelType", description = "汽油类型 92# 95# 98#")
    private String fuelType;

    @Schema(name = "unitPrice", description = "单价")
    private BigDecimal unitPrice;

    @Schema(name = "location", description = "消费地点")
    private String location;

    @Schema(name = "remark", description = "备注")
    private String remark;

    /**
     * @see com.huqing.common.enums.DeleteStatusEnum
     */
    @Schema(name = "isDeleted", description = "是否删除 0-否 1-是")
    @TableLogic
    private Integer isDeleted;

    @Schema(name = "createTime", description = "创建时间")
    private Timestamp createTime;

    @Schema(name = "updateTime", description = "修改时间")
    private Timestamp updateTime;
}
