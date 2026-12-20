package com.huqing.icu.model.req;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * @Description 用户车辆操作请求类（主键id + 用户ID）
 * @Author huqing
 * @Date 2026/12/17 21:55
 **/
@Schema(name = "UserCarInfoIdReq", description = "用户车辆操作请求类")
@Data
public class UserCarInfoIdReq {

    @NotNull(message = "车辆ID不能为空")
    @Schema(name = "id", description = "车辆主键id")
    private Long id;
}
