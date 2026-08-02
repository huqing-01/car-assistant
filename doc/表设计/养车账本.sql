--- 使用 费用编号，是因为汽车消费表里不能只存费用类型id，因为一旦费用类型删了又重建，则汽车消费表里的费用id就会变，所以得存费用类型

--- 有充电费、加油费、停车费、过路费、洗车费、保养费、保险费、维修费、违章罚款、改装配件、其他

--- 不需要额外建表的有：、
--- 买车注意：主要要买哪几个险种，别被坑，车垫、行车记录仪等赠品是不是原厂的
CREATE TABLE `car_expense_record`
(
    `id`                bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键id',
    `user_id`           bigint(20) NOT NULL  COMMENT '用户id',
    `user_car_id`       bigint(20) NOT NULL  COMMENT '用户汽车id',
    `expense_type`      varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT '' COMMENT '费用类型',
    `expense_type_code` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT '' COMMENT '费用类型编号',
    `expense_type_name` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT '' COMMENT '费用类型名称',
    `date`              varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT '' COMMENT '消费日期，格式为YYYY-MM-DD',
    `amount`            decimal(10, 2) NOT NULL COMMENT '花了多少钱',
    `coupon_amount`     decimal(10, 2)                                        DEFAULT 0 COMMENT '优惠券金额',
    `location`          varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT '' COMMENT '消费地点',
    `remark`            varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT '' COMMENT '备注',
    `is_deleted`        tinyint(1) DEFAULT 0 COMMENT '是否删除 0-否 1-是',
    `create_time`       timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`       timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '养车消费记录表';

