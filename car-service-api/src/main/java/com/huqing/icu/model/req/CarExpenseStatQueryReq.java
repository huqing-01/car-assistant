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

    // 此字段前端不需要传，后端自行获取
    @Schema(name = "userId", description = "用户id", hidden = true)
    private Long userId;

    @Schema(name = "queryStartDate", description = "开始时间")
    private String queryStartDate;

    @Schema(name = "queryEndDate", description = "结束时间")
    private String queryEndDate;

    @Schema(name = "carId", description = "车辆ID，选填：传了查指定车，不传查该用户全部车")
    private Long carId;
}
