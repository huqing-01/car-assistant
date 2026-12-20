package com.huqing.icu.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.sql.Timestamp;

/**
 * @Description 用户车辆信息表
 * @Author huqing
 * @Date 2026/9/14 10:00
 **/
@TableName("user_car_info")
@Data
public class UserCarInfo {

    @Schema(name = "id", description = "主键id")
    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(name = "userId", description = "用户ID")
    private Long userId;

    @Schema(name = "name", description = "车辆名称")
    private String name;

    @Schema(name = "consumeDate", description = "购车日期")
    private String consumeDate;

    @Schema(name = "licensePlateNumber", description = "车牌号")
    private String licensePlateNumber;

    /**
     * @see com.huqing.common.enums.IsOrNotEnum
     */
    @Schema(name = "isDefault", description = "是否默认 0-否 1-是")
    private Integer isDefault;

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
