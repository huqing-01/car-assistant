package com.huqing.icu.model.dto;

import com.huqing.common.model.req.PageReq;
import com.huqing.icu.enums.CarBusinessConfigTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @Description 车辆业务通用配置查询dto
 * @Author huqing
 * @Date 2026/6/20 14:37
 **/
@Data
public class CarBusinessConfigQueryDto extends PageReq {

    /**
     * @see CarBusinessConfigTypeEnum
     */
    @Schema(name = "configType", description = "配置类型：maintain(保养项目)、charge_platform(充电平台)、expense_type(费用类型)")
    private String configType;

    @Schema(name = "name", description = "平台名称")
    private String name;

    /**
     * @see com.huqing.common.enums.OpenStatusEnum
     */
    @Schema(name = "status", description = "状态 0-关闭 1-开启")
    private Integer status;
}
