package com.huqing.icu.model.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * @Description 新增或修改车系版本的请求类
 * @Author huqing
 * @Date 2026/6/30 22:12
 **/
@Schema(name = "CarVersionConfigSaveReq", description = "新增或修改车系版本的请求类")
@Data
@EqualsAndHashCode(callSuper = false) // 明确告诉 Lombok 不需要调用父类
public class CarVersionConfigSaveReq {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "年款id")
    private Long yearId;

    @Schema(description = "版本名称")
    private String versionName;

    @Schema(description = "BEV-纯电 PHEV-插电混动 EREV-增程 ICE-油车")
    private String energyType;

    @Schema(description = "电池容量，单位kwh，千瓦时")
    private BigDecimal batteryCapacity;

    @Schema(description = "总续航，单位km，千米")
    private Integer totalRange;
}
