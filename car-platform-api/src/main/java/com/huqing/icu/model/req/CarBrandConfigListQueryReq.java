package com.huqing.icu.model.req;

import com.huqing.common.model.req.PageReq;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @Description 汽车品牌列表查询的请求类
 * @Author huqing
 * @Date 2026/6/30 20:02
 **/
@Data
@EqualsAndHashCode(callSuper = false) // 明确告诉 Lombok 不需要调用父类
public class CarBrandConfigListQueryReq extends PageReq {

    @Schema(description = "品牌名称")
    private String brandName;

    @Schema(description = "父级品牌id，0表示一级品牌")
    private Long parentId;
}
