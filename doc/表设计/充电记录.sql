CREATE TABLE `car_charge_record`
(
    `id`                 bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键id',
    `user_id`            bigint(20) NOT NULL  COMMENT '用户ID',
    `expense_record_id`  bigint(20) NOT NULL  COMMENT '消费记录',
    `charge_type`        varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT '' COMMENT '充电类型 quick_charge-快充 slow_charge-慢充 home-charge-家充',
    `unit_price`         decimal(10, 2) NOT NULL COMMENT '充电单价',
    `kwh`                decimal(10, 2) NOT NULL COMMENT '充电度数',
    `charge_platform_id` bigint(20) NOT NULL  COMMENT '充电渠道ID',
    `is_deleted`         tinyint(1) DEFAULT 0 COMMENT '是否删除 0-否 1-是',
    `create_time`        timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`        timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '汽车充电记录表';