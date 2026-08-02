package com.huqing.icu.model.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @Description 新增或修改汽车保险记录的请求类
 * @Author huqing
 * @Date 2026/6/21 13:13
 **/
@Schema(name = "CarPremiumRecordSaveReq", description = "新增或修改汽车保险记录的请求类")
@Data
public class CarPremiumRecordSaveReq {

    @Schema(name = "insuredName", description = "受保人姓名，默认是空，也就是自己")
    private String insuredName;

    @Schema(name = "expenseRecordId", description = "保险到期日期")
    private String premiumEndDate;
}
