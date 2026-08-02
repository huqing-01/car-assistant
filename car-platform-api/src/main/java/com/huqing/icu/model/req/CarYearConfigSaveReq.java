package com.huqing.icu.model.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @Description 新增或修改车系年款配置的请求类
 * @Author huqing
 * @Date 2026/6/30 21:18
 **/
@Schema(name = "CarYearConfigSaveReq", description = "新增或修改车系年款配置的请求类")
@Data
public class CarYearConfigSaveReq {

    @Schema(name = "id", description = "主键ID")
    private Long id;

    @Schema(name = "seriesId", description = "车系id")
    private Long seriesId;

    @Schema(name = "year", description = "年款，比如2027")
    private Integer year;
}
