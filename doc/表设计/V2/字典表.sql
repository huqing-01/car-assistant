-- 字典表（业务字典 biz_dict + 字典项 biz_dict_item）
-- 说明：dict_code 为字典分类编码（varchar(64)），biz_dict_item.dict_code 与 biz_dict.dict_code 对应；
--      BizDictItemMapper.xml 按 dict_code 查询字典项。

CREATE TABLE IF NOT EXISTS `biz_dict`
(
    `id`          bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键id',
    `dict_code`   VARCHAR(64)  NOT NULL COMMENT '字典分类编码，如：charge_type',
    `dict_name`   VARCHAR(128) NOT NULL COMMENT '字典分类名称，如：充电类型',
    `sort`        INT          DEFAULT 0 COMMENT '排序号',
    `status`      TINYINT      DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    `remark`      VARCHAR(255) DEFAULT '' COMMENT '备注',
    `is_deleted`  tinyint(1) DEFAULT 0 COMMENT '是否删除 0-否 1-是',
    `create_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    PRIMARY KEY (`id`),
    KEY           `idx_dict_code` (`dict_code`)
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '业务字典表';

CREATE TABLE IF NOT EXISTS `biz_dict_item`
(
    `id`          bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键id',
    `dict_code`   VARCHAR(64)  NOT NULL COMMENT '字典分类编码，对应 biz_dict.dict_code，如：charge_type',
    `item_code`   VARCHAR(64)  NOT NULL COMMENT '字典项编码，业务唯一标识',
    `item_name`   VARCHAR(128) NOT NULL COMMENT '字典项展示名称',
    `sort`        INT          DEFAULT 0 COMMENT '排序号',
    `status`      TINYINT      DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    `remark`      VARCHAR(255) DEFAULT '' COMMENT '备注',
    `is_deleted`  tinyint(1) DEFAULT 0 COMMENT '是否删除 0-否 1-是',
    `create_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    PRIMARY KEY (`id`),
    KEY           `idx_dict_code` (`dict_code`)
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '业务字典子配置表';
