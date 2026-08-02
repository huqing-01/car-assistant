package com.huqing.common.base;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @Description 基础请求类，只有一个字段：请求ID
 * @Author zhengyh
 * @Date 2024/6/19 17:07
 **/
@Data
public class BasicVo {

    @Schema(name = "requestId", description = "请求ID")
    private String requestId;
}
