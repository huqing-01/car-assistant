package com.huqing.icu.model.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.huqing.common.enums.OpenStatusEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.sql.Timestamp;

/**
 * @Description 业务字典表
 * @Author huqing
 * @Date 2026/9/13 13:38
 **/
@TableName("biz_dict")
@Data
public class BizDict {

    @Schema(name = "id", description = "主键id")
    @TableId("id")
    private Long id;

    @Schema(name = "dictCode", description = "'字典分类编码'")
    private String dictCode;

    @Schema(name = "dictName", description = "'字典分类名称，如：充电类型'")
    private String dictName;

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
