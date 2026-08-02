package com.huqing.common.model.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @Description 公共的分页请求类
 * @Author huqing
 * @Date 2025/4/28 16:48
 **/
@Schema(name = "PageReq", description = "公共的分页请求类")
@Data
public class PageReq {

    @Schema(name = "pageIndex", description = "当前页码")
    private Integer pageIndex;

    @Schema(name = "pageSize", description = "每页大小")
    private Integer pageSize;

    //此字段是后端计算值，不需要前端传参数
    @Schema(name = "startIndex", description = "起始页", hidden = true)
    private Integer startIndex;

}
