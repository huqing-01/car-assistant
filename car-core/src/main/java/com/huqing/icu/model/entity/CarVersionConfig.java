package com.huqing.icu.model.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.huqing.common.enums.OpenStatusEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.sql.Timestamp;

/**
 * @Description 车系版本配置表
 * @Author huqing
 * @Date 2026/6/30 19:19
 **/
@TableName("car_version_config")
@Data
public class CarVersionConfig {

    @Schema(name = "id", description = "主键id")
    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(name = "yearId", description = "年款id")
    private Long yearId;

    @Schema(name = "versionName", description = "版本名称")
    private String versionName;

    @Schema(name = "versionName", description = "类型 BEV-纯电 PHEV-插电混动 EREV-增程 ICE-油车")
    private String energyType;

    @Schema(name = "batteryCapacity", description = "电池容量")
    private BigDecimal batteryCapacity;

    @Schema(name = "totalRange", description = "总续航")
    private Integer totalRange;

    @TableField(exist = false)
    @Schema(name = "brandId", description = "品牌id")
    private Long brandId;

    @TableField(exist = false)
    @Schema(name = "brandName", description = "品牌名称")
    private String brandName;

    @TableField(exist = false)
    @Schema(name = "seriesId", description = "车系id")
    private Long seriesId;

    @TableField(exist = false)
    @Schema(name = "seriesName", description = "车系名称")
    private String seriesName;

    @TableField(exist = false)
    @Schema(name = "year", description = "年款")
    private Integer year;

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
