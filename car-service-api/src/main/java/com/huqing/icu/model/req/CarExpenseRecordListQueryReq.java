package com.huqing.icu.model.req;

import com.huqing.common.model.req.PageReq;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @Description 查询汽车消费记录列表的请求类，每页固定20条
 * @Author huqing
 * @Date 2026/12/17 22:35
 **/
@Schema(name = "CarExpenseRecordListQueryReq", description = "查询汽车消费记录列表的请求类，每页固定20条")
@Data
public class CarExpenseRecordListQueryReq extends PageReq {

    // 此字段前端不需要传，后端自行获取
    @Schema(name = "userId", description = "用户id", hidden = true)
    private Long userId;
}
