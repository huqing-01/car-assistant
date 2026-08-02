CREATE TABLE `car_toll_record`
(
    `id`                 bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键id',
    `user_id`            bigint(20) NOT NULL  COMMENT '用户ID',
    `expense_record_id`  bigint(20) NOT NULL  COMMENT '消费记录',
    `start_station_name` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT '' COMMENT '收费站进站名称',
    `end_station_name`   varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT '' COMMENT '收费站出站名称',
    `is_deleted`         tinyint(1) DEFAULT 0 COMMENT '是否删除 0-否 1-是',
    `create_time`        timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`        timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '汽车过路费记录表';