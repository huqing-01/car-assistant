CREATE TABLE `car_wash_record`
(
    `id`                bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键id',
    `user_id`           bigint(20) NOT NULL  COMMENT '用户ID',
    `expense_record_id` bigint(20) NOT NULL  COMMENT '消费记录',
    `wash_type_id`      bigint(20) NOT NULL COMMENT '洗车方式ID',
    `wash_type_name`    varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT '' COMMENT '洗车方式名称',
    `is_deleted`        tinyint(1) DEFAULT 0 COMMENT '是否删除 0-否 1-是',
    `create_time`       timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`       timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '洗车记录表';