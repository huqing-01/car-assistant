package com.huqing.icu.model.req;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * @Description 车辆业务通用配置新增或修改的请求类
 * @Author huqing
 * @Date 2026/6/20 14:34
 **/
@Schema(name = "CarBusinessConfigSaveReq", description = "车辆业务通用配置新增或修改的请求类")
@Data
public class CarBusinessConfigSaveReq {

    @Schema(name = "id", description = "主键ID")
    private Long id;

    @NotBlank
    @Schema(name = "name", description = "平台名称")
    private String name;
}
