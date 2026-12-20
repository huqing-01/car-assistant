CREATE TABLE `car_maintain_record`
(
    `id`                    bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键id',
    `user_id`               bigint(20) NOT NULL  COMMENT '用户ID',
    `expense_record_id`     bigint(20) NOT NULL  COMMENT '消费记录',
    `maintain_item_id`      varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT '' COMMENT '保养项目id',
    `maintain_item_name`    varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT '' COMMENT '保养项目名称',
    `current_mileage`       int(8) NOT NULL COMMENT '当前里程',
    `next_maintain_mileage` int(8) NOT NULL COMMENT '下次保养里程',
    `next_maintain_date`    varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT '' COMMENT '下次保养日期，格式为YYYY-MM-DD',
    `is_deleted`            tinyint(1) DEFAULT 0 COMMENT '是否删除 0-否 1-是',
    `create_time`           timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`           timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '保养记录表';