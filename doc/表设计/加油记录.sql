CREATE TABLE `car_refuel_record`
(
    `id`                bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键id',
    `user_id`           bigint(20) NOT NULL  COMMENT '用户ID',
    `expense_record_id` bigint(20) NOT NULL  COMMENT '消费记录',
    `fuel_grade`        varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT '' COMMENT '汽油类型 92# 95# 98#',
    `unit_price`        decimal(10, 2) NOT NULL COMMENT '油的单价',
    `is_deleted`        tinyint(1) DEFAULT 0 COMMENT '是否删除 0-否 1-是',
    `create_time`       timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`       timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '汽车加油记录表';