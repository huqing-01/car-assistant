package com.huqing.icu.model.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.huqing.common.enums.OpenStatusEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.sql.Timestamp;

/**
 * @Description 业务字典子配置表
 * @Author huqing
 * @Date 2026/9/13 13:42
 **/
@TableName("biz_dict_item")
@Data
public class BizDictItem {

    @Schema(name = "id", description = "主键id")
    @TableId("id")
    private Long id;

    @Schema(name = "dictCode", description = "字典分类编码，如：charge_type，与 biz_dict.dict_code 对应")
    private String dictCode;

    @Schema(name = "itemCode", description = "字典项编码，业务唯一标识")
    private String itemCode;

    @Schema(name = "itemName", description = "字典项展示名称")
    private String itemName;

    @Schema(name = "sort", description = "排序号")
    private Integer sort;

    /**
     * @see OpenStatusEnum
     */
    @Schema(name = "status", description = "总开关 0-关闭 1-启用")
    private Integer status;

    @Schema(name = "remark", description = "备注")
    private String remark;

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
