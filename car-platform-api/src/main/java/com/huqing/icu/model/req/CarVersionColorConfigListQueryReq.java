package com.huqing.icu.model.req;

import com.huqing.common.model.req.PageReq;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @Description 查询汽车版本颜色配置列表的请求类
 * @Author huqing
 * @Date 2026/6/30 22:44
 **/
@Schema(name = "CarVersionColorConfigListQueryReq", description = "查询汽车版本颜色配置列表的请求类")
@Data
@EqualsAndHashCode(callSuper = false) // 明确告诉 Lombok 不需要调用父类
public class CarVersionColorConfigListQueryReq extends PageReq {

    @Schema(description = "版本ID")
    private Long versionId;

    @Schema(description = "颜色名称")
    private String colorName;
}
