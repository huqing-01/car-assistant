package com.huqing.icu.model.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @Description 新增或修改加油记录的请求类
 * @Author huqing
 * @Date 2026/6/20 21:06
 **/
@Schema(name = "CarRefuelRecordSaveReq", description = "新增或修改加油记录的请求类")
@Data
public class CarRefuelRecordSaveReq extends CarExpenseRecordSaveReq {

    @Schema(name = "fuelGrade", description = "汽油类型 92# 95# 98#")
    private String fuelGrade;

    @Schema(name = "unitPrice", description = "油的单价")
    private String unitPrice;
}
