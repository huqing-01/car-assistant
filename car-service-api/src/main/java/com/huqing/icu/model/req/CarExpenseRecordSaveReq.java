package com.huqing.icu.model.req;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @Description 新增养车消费记录的请求类
 * @Author huqing
 * @Date 2026/6/20 15:52
 **/
@Schema(name = "CarExpenseRecordSaveReq", description = "新增养车消费记录的请求类")
@Data
public class CarExpenseRecordSaveReq {

    @NotNull
    @Schema(name = "userCarId", description = "用户汽车id")
    private Long userCarId;

    @NotNull
    @Schema(name = "expenseType", description = "费用类型id")
    private String expenseTypeId;

    @NotNull
    @Schema(name = "date", description = "消费日期，格式为YYYY-MM-DD")
    private String date;

    @NotNull
    @Schema(name = "amount", description = "花了多少钱")
    private BigDecimal amount;

    @Schema(name = "couponAmount", description = "优惠券金额")
    private BigDecimal couponAmount;

    @Schema(name = "location", description = "消费地点")
    private String location;

    @Schema(name = "remark", description = "备注")
    private String remark;

}
