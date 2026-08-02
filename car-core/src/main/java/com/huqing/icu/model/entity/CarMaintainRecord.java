package com.huqing.icu.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.sql.Timestamp;

/**
 * @Description 汽车保养记录表
 * @Author huqing
 * @Date 2026/6/19 20:30
 **/
@TableName("car_maintain_record")
@Data
public class CarMaintainRecord {

    @Schema(name = "id", description = "主键id")
    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(name = "userId", description = "用户ID")
    private Long userId;

    @Schema(name = "expenseRecordId", description = "消费记录")
    private Long expenseRecordId;

    @Schema(name = "maintainItemId", description = "保养项目id")
    private String maintainItemId;

    @Schema(name = "maintainItemName", description = "保养项目名称")
    private String maintainItemName;

    @Schema(name = "currentMileage", description = "当前里程")
    private Integer currentMileage;

    @Schema(name = "nextMaintainMileage", description = "下次保养里程")
    private Integer nextMaintainMileage;

    @Schema(name = "nextMaintainDate", description = "下次保养日期，格式为YYYY-MM-DD")
    private String nextMaintainDate;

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
