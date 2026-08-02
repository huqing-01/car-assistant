package com.huqing.icu.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.huqing.common.enums.OpenStatusEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.sql.Timestamp;

/**
 * @Description 汽车品牌配置表
 * @Author huqing
 * @Date 2026/6/30 19:07
 **/
@TableName("car_brand_config")
@Data
public class CarBrandConfig {

    @Schema(name = "id", description = "主键id")
    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(name = "brandName", description = "'品牌名称'")
    private String brandName;

    @Schema(name = "parentId", description = "父级品牌id，0表示一级品牌")
    private Long parentId;

    @TableField(exist = false)
    @Schema(name = "parentBrandName", description = "父级品牌名称")
    private String parentBrandName;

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

    @Schema(name = "createBy", description = "创建人ID")
    private Long createBy;

    @Schema(name = "updateBy", description = "修改人ID")
    private Long updateBy;

    @Schema(name = "createTime", description = "创建时间")
    private Timestamp createTime;

    @Schema(name = "updateTime", description = "修改时间")
    private Timestamp updateTime;
}
