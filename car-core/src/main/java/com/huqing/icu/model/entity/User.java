package com.huqing.icu.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.sql.Timestamp;

/**
 * @Description 小程序用户表
 * @Author huqing
 * @Date 2026/12/17 23:15
 **/
@TableName("`user`")
@Data
public class User {

    @Schema(name = "id", description = "主键id")
    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(name = "openid", description = "微信小程序openid")
    private String openid;

    @Schema(name = "unionid", description = "微信开放平台unionid")
    private String unionid;

    @Schema(name = "nickname", description = "昵称")
    private String nickname;

    @Schema(name = "avatarUrl", description = "头像地址")
    private String avatarUrl;

    /**
     * @see com.huqing.common.enums.OpenStatusEnum
     */
    @Schema(name = "status", description = "状态 1-正常 0-禁用")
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
