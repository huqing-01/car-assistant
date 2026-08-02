package com.huqing.icu.model.req;

import com.huqing.common.model.req.PageReq;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @Description 查询车系版本列表的请求类
 * @Author huqing
 * @Date 2026/6/30 22:16
 **/
@Schema(name = "CarVersionConfigListQueryReq", description = "查询车系版本列表的请求类")
@Data
@EqualsAndHashCode(callSuper = false) // 明确告诉 Lombok 不需要调用父类
public class CarVersionConfigListQueryReq extends PageReq {

    @Schema(description = "年款id")
    private Long yearId;

    @Schema(description = "版本名称")
    private String versionName;

    @Schema(description = "BEV-纯电 PHEV-插电混动 EREV-增程 ICE-油车")
    private String energyType;
}
