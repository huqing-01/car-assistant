package com.huqing.icu.model.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @Description 新增或修改汽车版本颜色配置的请求类
 * @Author huqing
 * @Date 2026/6/30 22:41
 **/
@Schema(name = "CarVersionColorConfigSaveReq", description = "新增或修改汽车版本颜色配置的请求类")
@Data
@EqualsAndHashCode(callSuper = false) // 明确告诉 Lombok 不需要调用父类
public class CarVersionColorConfigSaveReq {

    @Schema(description = "id")
    private Long id;

    @Schema(description = "版本ID")
    private Long versionId;

    @Schema(description = "颜色名称")
    private String colorName;

    @Schema(description = "颜色值")
    private String colorCode;
}
