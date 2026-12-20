package com.huqing.icu.model.vo;

import com.huqing.icu.model.entity.UserCarInfo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @Description 用户默认车辆信息返回类
 * @Author huqing
 * @Date 2026/12/17 21:55
 **/
@Schema(name = "UserCarInfoDefaultVo", description = "用户默认车辆信息返回类")
@Data
public class UserCarInfoDefaultVo {

    @Schema(name = "defaultCar", description = "默认车辆信息，没有默认车辆时为null")
    private UserCarInfo defaultCar;

    @Schema(name = "totalCount", description = "用户车辆总数")
    private Integer totalCount;
}
