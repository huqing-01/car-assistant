package com.huqing.icu.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @Description 按消费类型分组的统计DTO
 * @Author huqing
 * @Date 2026/12/17 22:55
 **/
@Data
public class CarExpenseTypeStatDto {

    @Schema(name = "type", description = "消费类型")
    private String type;

    @Schema(name = "totalAmount", description = "该类型总金额")
    private BigDecimal totalAmount;

    @Schema(name = "totalCount", description = "该类型笔数")
    private Integer totalCount;
}
