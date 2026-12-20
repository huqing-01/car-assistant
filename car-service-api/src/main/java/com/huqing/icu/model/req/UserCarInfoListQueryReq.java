package com.huqing.icu.model.req;

import com.huqing.common.model.req.PageReq;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @Description 查询用户车辆列表的请求类，每页固定20条
 * @Author huqing
 * @Date 2026/12/17 21:55
 **/
@Schema(name = "UserCarInfoListQueryReq", description = "查询用户车辆列表的请求类，每页固定20条")
@Data
public class UserCarInfoListQueryReq extends PageReq {


    // 此字段前端不需要传，后端自行获取
    @Schema(name = "userId", description = "用户id", hidden = true)
    private Long userId;
}
