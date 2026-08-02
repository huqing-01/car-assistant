package com.huqing.icu.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.sql.Timestamp;

/**
 * @Description 洗车记录表
 * @Author huqing
 * @Date 2026/6/20 21:58
 **/
@TableName("car_wash_record")
@Data
public class CarWashRecord {

    @Schema(name = "id", description = "主键id")
    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(name = "userId", description = "用户ID")
    private Long userId;

    @Schema(name = "expenseRecordId", description = "消费记录")
    private Long expenseRecordId;

    @Schema(name = "washTypeId", description = "洗车方式ID")
    private Long washTypeId;

    @Schema(name = "washTypeName", description = "洗车方式名称")
    private String washTypeName;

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
