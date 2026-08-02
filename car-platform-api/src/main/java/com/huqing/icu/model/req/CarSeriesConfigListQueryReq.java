package com.huqing.icu.model.req;

import com.huqing.common.model.req.PageReq;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @Description
 * @Author huqing
 * @Date 2026/6/30 20:52
 **/
@Schema(name = "CarSeriesConfigListQueryReq", description = "查询车系列表的请求类")
@Data
@EqualsAndHashCode(callSuper = false) // 明确告诉 Lombok 不需要调用父类
public class CarSeriesConfigListQueryReq extends PageReq {

    @Schema(description = "品牌id")
    private Long brandId;

    @Schema(description = "车系名称")
    private String seriesName;
}
