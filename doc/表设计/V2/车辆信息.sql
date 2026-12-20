CREATE TABLE `user_car_info`
(
    `id`                   bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键id',
    `user_id`              bigint(20) NOT NULL  COMMENT '用户ID',
    `name`                 varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT '' COMMENT '车辆名称',
    `consume_date`         varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT '' COMMENT '购车日期',
    `license_plate_number` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT '' COMMENT '车牌号',
    `is_default`           tinyint(1) DEFAULT 0 COMMENT '是否默认 0-否 1-是',
    `is_deleted`           tinyint(1) DEFAULT 0 COMMENT '是否删除 0-否 1-是',
    `create_time`          timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`          timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    PRIMARY KEY (`id`),
    KEY                    `idx_user_id` (`user_id`)
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '用户车辆信息';