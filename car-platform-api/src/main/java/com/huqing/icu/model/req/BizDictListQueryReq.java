package com.huqing.icu.model.req;

import com.huqing.common.model.req.PageReq;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @Description 查询业务字典的请求类
 * @Author huqing
 * @Date 2026/9/13 13:55
 **/
@Schema(name = "BizDictListQueryReq", description = "查询业务字典的请求类")
@Data
public class BizDictListQueryReq extends PageReq {

    @Schema(description = "字典编码")
    private String dictCode;

    @Schema(description = "字典名称")
    private String dictName;
}
