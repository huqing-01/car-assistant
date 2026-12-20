package com.huqing.icu.model.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @Description 消费记录统计查询请求类
 * @Author huqing
 * @Date 2026/12/17 22:55
 **/
@Schema(name = "CarExpenseStatQueryReq", description = "消费记录统计查询请求类")
@Data
public class CarExpenseStatQueryReq {

    @Schema(name = "time", description = "时间，选填：年份如2026，月份如2026-12，不传默认查全部")
    private String time;

    @Schema(name = "carId", description = "车辆ID，选填：传了查指定车，不传查该用户全部车")
    private Long carId;
}
