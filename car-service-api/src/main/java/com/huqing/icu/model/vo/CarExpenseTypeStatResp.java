package com.huqing.icu.model.vo;

import com.huqing.icu.enums.CarExpenseTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @Description 按消费类型统计返回类
 * @Author huqing
 * @Date 2026/12/17 22:55
 **/
@Schema(name = "CarExpenseTypeStatVo", description = "按消费类型统计返回类")
@Data
public class CarExpenseTypeStatResp {

    /**
     * @see CarExpenseTypeEnum
     */
    @Schema(name = "type", description = "消费类型code")
    private String type;

    @Schema(name = "typeName", description = "消费类型名称")
    private String typeName;

    @Schema(name = "totalAmount", description = "该类型总金额")
    private BigDecimal totalAmount;

    @Schema(name = "totalCount", description = "该类型记录次数")
    private Integer totalCount;

    @Schema(name = "percent", description = "该类型总金额占所有类型总金额的百分比，保留2位小数")
    private BigDecimal percent;
}
