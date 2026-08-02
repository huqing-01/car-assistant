package com.huqing.icu.model.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @Description 新增或修改汽车保养记录的请求类
 * @Author huqing
 * @Date 2026/6/20 21:24
 **/
@Schema(name = "CarMaintainRecordSaveReq", description = "新增或修改汽车保养记录的请求类")
@Data
public class CarMaintainRecordSaveReq extends CarExpenseRecordSaveReq {

    @Schema(name = "expenseRecordId", description = "消费记录ID")
    private Long expenseRecordId;

    @Schema(name = "maintainItemId", description = "保养项目id")
    private Long maintainItemId;

    @Schema(name = "maintainItemName", description = "保养项目名称")
    private String maintainItemName;

    @Schema(name = "currentMileage", description = "当前里程")
    private Integer currentMileage;

    @Schema(name = "nextMaintainMileage", description = "下次保养里程")
    private Integer nextMaintainMileage;

    @Schema(name = "nextMaintainDate", description = "下次保养日期，格式为YYYY-MM-DD")
    private String nextMaintainDate;

}
