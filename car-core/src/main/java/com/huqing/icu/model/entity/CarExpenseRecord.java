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
 * @Description 汽车消费历史
 * @Author huqing
 * @Date 2026/6/19 20:22
 **/
@TableName("car_expense_record")
@Data
public class CarExpenseRecord {

    @Schema(name = "id", description = "主键id")
    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(name = "useId", description = "用户id")
    private Long userId;

    @Schema(name = "userCarId", description = "用户汽车id")
    private Long userCarId;

    @Schema(name = "expenseType", description = "费用类型")
    private String expenseType;

    @Schema(name = "expenseTypeCode", description = "费用类型编号")
    private String expenseTypeCode;

    @Schema(name = "expenseTypeName", description = "费用类型名称")
    private String expenseTypeName;

    @Schema(name = "date", description = "消费日期，格式为YYYY-MM-DD")
    private String date;

    @Schema(name = "amount", description = "花了多少钱")
    private BigDecimal amount;

    @Schema(name = "couponAmount", description = "优惠券金额")
    private BigDecimal couponAmount;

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
