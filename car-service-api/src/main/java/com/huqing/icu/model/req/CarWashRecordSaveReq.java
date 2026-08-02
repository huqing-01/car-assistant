package com.huqing.icu.model.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @Description 新增或修改洗车记录的请求类
 * @Author huqing
 * @Date 2026/6/20 22:03
 **/
@Schema(name = "CarWashRecordSaveReq", description = "新增或修改洗车记录的请求类")
@Data
public class CarWashRecordSaveReq extends CarExpenseRecordSaveReq {

    @Schema(name = "washTypeId", description = "洗车方式ID")
    private Long washTypeId;

    @Schema(name = "washTypeName", description = "洗车方式名称")
    private String washTypeName;

}
