package com.huqing.icu.model.req;

import com.huqing.common.model.req.PageReq;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @Description 查询汽车年款配置列表的请求类
 * @Author huqing
 * @Date 2026/6/30 21:20
 **/
@Schema(name = "CarYearConfigListQueryReq", description = "查询汽车年款配置列表的请求类")
@Data
@EqualsAndHashCode(callSuper = false) // 明确告诉 Lombok 不需要调用父类
public class CarYearConfigListQueryReq extends PageReq {

    @Schema(name = "seriesId", description = "车系id")
    private Long seriesId;

    @Schema(name = "year", description = "年款，比如2027")
    private Integer year;
}
