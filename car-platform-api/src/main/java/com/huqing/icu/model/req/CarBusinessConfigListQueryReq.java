package com.huqing.icu.model.req;

import com.huqing.common.model.req.PageReq;
import com.huqing.icu.enums.CarBusinessConfigTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @Description 车辆通用业务配置列表查询的请求类
 * @Author huqing
 * @Date 2026/6/20 14:33
 **/
@Schema(name = "CarBusinessConfigListQueryReq", description = "车辆通用业务配置列表查询的请求类")
@Data
@EqualsAndHashCode(callSuper = false) // 明确告诉 Lombok 不需要调用父类
public class CarBusinessConfigListQueryReq extends PageReq {

    /**
     * @see CarBusinessConfigTypeEnum
     */
    @Schema(name = "configType", description = "配置类型：maintain(保养项目)、charge_platform(充电平台)、expense_type(费用类型)")
    private String configType;

    @Schema(name = "name", description = "名称")
    private String name;

    /**
     * @see com.huqing.common.enums.OpenStatusEnum
     */
    @Schema(name = "status", description = "状态 0-关闭 1-开启")
    private Integer status;
}
