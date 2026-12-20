CREATE TABLE `car_expense_record`
(
    `id`          bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键id',
    `user_id`     bigint(20) NOT NULL  COMMENT '用户ID',
    `car_id`      bigint(20) NOT NULL  COMMENT '汽车ID',
    `date`        varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT '' COMMENT '消费日期',
    `amount`      decimal(10, 2)                                        DEFAULT 0 COMMENT '金额',
    `type`        varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT '' COMMENT '消费类型 charge-充电费 fuel-加油费 parking-停车费 highway-高速费 wash-洗车费 maintenance-保养费 insurance-保险费 repair-维修费 violation_fine-违章罚款 modification_parts-改装配件 other-其它',
    `charge_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT '' COMMENT '充电类型 quick_charge-快充 slow_charge-慢充 home_charge-家充 flash_charge-闪充 battery_swap-换电',
    `fuel_type`   varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT '' COMMENT '汽油类型 92# 95# 98#',
    `unit_price`  decimal(10, 2)                                        DEFAULT 0 COMMENT '单价',
    `location`    varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT '' COMMENT '消费地点',
    `remark`      varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT '' COMMENT '备注',
    `is_deleted`  tinyint(1) DEFAULT 0 COMMENT '是否删除 0-否 1-是',
    `create_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    PRIMARY KEY (`id`),
    KEY           `idx_user_id` (`user_id`),
    KEY           `idx_car_id` (`car_id`)
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '汽车消费记录表';
