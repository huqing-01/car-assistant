package com.huqing.icu.model.req;

import com.huqing.common.model.req.PageReq;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @Description 查询业务字典项的请求类
 * @Author huqing
 * @Date 2026/9/13 13:55
 **/
@Schema(name = "BizDictItemListQueryReq", description = "查询业务字典项的请求类")
@Data
public class BizDictItemListQueryReq extends PageReq {

    @Schema(description = "字典项编码")
    private String itemCode;

    @Schema(description = "字典项名称")
    private String itemName;
}
