package com.huqing.icu.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.huqing.icu.enums.CarChargeTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.sql.Timestamp;

/**
 * @Description 汽车充电记录
 * @Author huqing
 * @Date 2026/6/19 20:26
 **/
@TableName("car_charge_record")
@Data
public class CarChargeRecord {

    @Schema(name = "id", description = "主键id")
    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(name = "userId", description = "用户ID")
    private Long userId;

    @Schema(name = "expenseRecordId", description = "消费记录id")
    private Long expenseRecordId;

    /**
     * @see CarChargeTypeEnum
     */
    @Schema(name = "chargeType", description = "充电类型 quick_charge-快充 slow_charge-慢充 home-charge-家充")
    private String chargeType;

    @Schema(name = "unitPrice", description = "充电单价")
    private BigDecimal unitPrice;

    @Schema(name = "kwh", description = "充电度数")
    private BigDecimal kwh;

    @Schema(name = "chargePlatformId", description = "充电渠道ID")
    private Long chargePlatformId;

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
