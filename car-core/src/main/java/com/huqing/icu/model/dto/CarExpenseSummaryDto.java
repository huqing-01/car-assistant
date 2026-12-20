package com.huqing.icu.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @Description 消费记录汇总统计DTO
 * @Author huqing
 * @Date 2026/12/17 22:55
 **/
@Data
public class CarExpenseSummaryDto {

    @Schema(name = "totalAmount", description = "总金额")
    private BigDecimal totalAmount;

    @Schema(name = "totalCount", description = "总笔数")
    private Integer totalCount;
}
