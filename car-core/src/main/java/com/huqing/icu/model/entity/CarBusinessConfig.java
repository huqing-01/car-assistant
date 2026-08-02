package com.huqing.icu.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.huqing.common.enums.OpenStatusEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.sql.Timestamp;

/**
 * @Description 车辆业务通用配置表
 * @Author huqing
 * @Date 2026/6/19 20:24
 **/
@TableName("car_business_config")
@Data
public class CarBusinessConfig {

    @Schema(name = "id", description = "主键id")
    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(name = "configType", description = "配置类型：maintain(保养项目)、charge_platform(充电平台)、expense_type(费用类型)")
    private String configType;

    @Schema(name = "code", description = "编码")
    private String code;

    @Schema(name = "name", description = "名称")
    private String name;

    @Schema(name = "icon", description = "图标")
    private String icon;

    /**
     * @see OpenStatusEnum
     */
    @Schema(name = "status", description = "总开关 0-关闭 1-启用")
    private Integer status;

    /**
     * @see com.huqing.common.enums.DeleteStatusEnum
     */
    @Schema(name = "isDeleted", description = "是否删除 0-否 1-是")
    @TableLogic
    private Integer isDeleted;

    @Schema(name = "createTime", description = "创建时间")
    private Timestamp createTime;

    @Schema(name = "updateTime", description = "修改时间")
    private Timestamp updateTime;
}
