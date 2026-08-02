package com.huqing.icu.model.req;

import com.huqing.icu.enums.CarChargeTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @Description 汽车充电记录新增的请求类
 * @Author huqing
 * @Date 2026/6/20 15:44
 **/
@Schema(name = "CarChargeRecordSaveReq", description = "汽车充电记录新增的请求类")
@Data
public class CarChargeRecordSaveReq extends CarExpenseRecordSaveReq {

    /**
     * @see CarChargeTypeEnum
     */
    @Schema(name = "chargeType", description = "充电类型 quick_charge-快充 slow_charge-慢充 home_charge-家充")
    private String chargeType;

    @Schema(name = "unitPrice", description = "充电单价")
    private BigDecimal unitPrice;

    @Schema(name = "kwh", description = "充电度数")
    private BigDecimal kwh;

    @Schema(name = "chargePlatformId", description = "充电渠道ID")
    private Long chargePlatformId;
}
