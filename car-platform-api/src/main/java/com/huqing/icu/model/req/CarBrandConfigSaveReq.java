package com.huqing.icu.model.req;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * @Description 新增或修改汽品牌的请求类
 * @Author huqing
 * @Date 2026/6/30 19:36
 **/
@Schema(name = "CarBrandConfigSaveReq", description = "新增或修改汽品牌的请求类")
@Data
public class CarBrandConfigSaveReq {

    @Schema(name = "id", description = "主键ID")
    private Long id;

    @NotBlank
    @Schema(name = "brandName", description = "品牌名称")
    private String brandName;
}
