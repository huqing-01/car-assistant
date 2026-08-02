package com.huqing.icu.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.sql.Timestamp;

/**
 * @Description 用户汽车表
 * @Author huqing
 * @Date 2026/6/20 18:17
 **/
@TableName("user_car")
@Data
public class UserCar {

    @Schema(name = "id", description = "主键id")
    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(name = "userId", description = "用户ID")
    private Long userId;

    @Schema(name = "brandId", description = "品牌id")
    private Long brandId;

    @Schema(name = "brandName", description = "品牌名称")
    private String brandName;

    @Schema(name = "seriesId", description = "车系ID")
    private Long seriesId;

    @Schema(name = "seriesName", description = "车系名称")
    private String seriesName;

    @Schema(name = "yearId", description = "年款id")
    private Long yearId;

    @Schema(name = "year", description = "年款，比如2027")
    private Integer year;

    @Schema(name = "versionId", description = "版本id")
    private Long versionId;

    @Schema(name = "versionName", description = "版本名称")
    private String versionName;

    @Schema(name = "colorId", description = "颜色ID")
    private Long colorId;

    @Schema(name = "colorName", description = "颜色名称")
    private String colorName;

    @Schema(name = "colorCode", description = "颜色值")
    private String colorCode;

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
