package com.huqing.icu.model.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.huqing.common.enums.OpenStatusEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.sql.Timestamp;

/**
 * @Description 车系年款配置
 * @Author huqing
 * @Date 2026/6/30 19:13
 **/
@TableName("car_year_config")
@Data
public class CarYearConfig {

    @Schema(name = "id", description = "主键id")
    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(name = "seriesId", description = "所属车系ID")
    private Long seriesId;

    @Schema(name = "year", description = "年款，比如2027")
    private Integer year;

    @TableField(exist = false)
    @Schema(name = "brandId", description = "品牌id")
    private Long brandId;

    @TableField(exist = false)
    @Schema(name = "brandName", description = "品牌名称")
    private String brandName;

    @TableField(exist = false)
    @Schema(name = "seriesName", description = "车系名称")
    private String seriesName;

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
