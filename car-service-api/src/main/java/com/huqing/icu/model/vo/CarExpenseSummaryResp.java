package com.huqing.icu.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @Description 消费记录汇总统计返回类
 * @Author huqing
 * @Date 2026/12/17 22:55
 **/
@Schema(name = "CarExpenseSummaryResp", description = "消费记录汇总统计返回类")
@Data
public class CarExpenseSummaryResp {

    @Schema(name = "totalAmount", description = "总共花了多少钱")
    private BigDecimal totalAmount = BigDecimal.ZERO;

    @Schema(name = "totalCount", description = "总共花了多少笔")
    private Integer totalCount = 0;
}
