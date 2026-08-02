package com.huqing.common.model.req;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * @Description ID公共参数
 * @Author huqing
 * @Date 2026/4/9 16:22
 **/
@Schema(name = "IdReq", description = "ID公共参数")
@Data
public class IdReq {

    @NotNull(message = "id 不能为空")
    @Schema(name = "id", description = "主键ID")
    private Long id;
}
