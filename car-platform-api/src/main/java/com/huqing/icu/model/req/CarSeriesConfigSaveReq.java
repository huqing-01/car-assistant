package com.huqing.icu.model.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @Description 新增或修改车系的请求类
 * @Author huqing
 * @Date 2026/6/30 20:49
 **/
@Schema(name = "CarSeriesConfigSaveReq", description = "新增或修改车系的请求类")
@Data
public class CarSeriesConfigSaveReq {

    @Schema(name = "id", description = "主键ID")
    private Long id;

    @Schema(name = "brandId", description = "品牌id")
    private Long brandId;

    @Schema(name = "seriesName", description = "车系名称")
    private String seriesName;
}
