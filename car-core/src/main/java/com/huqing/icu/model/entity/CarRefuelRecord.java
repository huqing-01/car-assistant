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
 * @Description 汽车加油记录表
 * @Author huqing
 * @Date 2026/6/19 20:32
 **/
@TableName("car_refuel_record")
@Data
public class CarRefuelRecord {

    @Schema(name = "id", description = "主键id")
    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(name = "userId", description = "用户ID")
    private Long userId;

    @Schema(name = "expenseRecordId", description = "消费记录")
    private Long expenseRecordId;

    @Schema(name = "fuelGrade", description = "汽油类型 92# 95# 98#")
    private String fuelGrade;

    @Schema(name = "unitPrice", description = "油的单价")
    private BigDecimal unitPrice;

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
