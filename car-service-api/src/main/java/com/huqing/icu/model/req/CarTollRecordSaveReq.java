package com.huqing.icu.model.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @Description 新增或修改汽车过路费的请求类
 * @Author huqing
 * @Date 2026/6/21 13:29
 **/
@Schema(name = "CarTollRecordSaveReq", description = "新增或修改汽车过路费的请求类")
@Data
public class CarTollRecordSaveReq extends CarExpenseRecordSaveReq {

    @Schema(name = "startStationName", description = "收费站进站名称")
    private String startStationName;

    @Schema(name = "endStationName", description = "收费站出站名称")
    private String endStationName;
}
