CREATE TABLE `car_loan_calculate`
(
    `id`                   bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键id',
    `user_id`              bigint(20) NOT NULL  COMMENT '用户ID',
    `total_price`          decimal(10, 2) NOT NULL COMMENT '裸车价',
    `down_payment_ratio`   decimal(10, 2) NOT NULL COMMENT '首付比例',
    `loan_duration`        int(8) DEFAULT 0 COMMENT '贷款期限',
    `annual_interest_rate` decimal(5, 4)  DEFAULT 0.0000 COMMENT '年利率 (如 0.035 表示 3.5%)',
    `interest_free_months` int(8) DEFAULT 0 COMMENT '免息期限',
    `purchase_tax_amount`  decimal(10, 2) DEFAULT 0 COMMENT '购置税金额',
    `premium_amount`       decimal(10, 2) DEFAULT 0 COMMENT '保险费金额',
    `registration_amount`  decimal(10, 2) DEFAULT 0 COMMENT '上牌费金额',
    `other_amount`         decimal(10, 2) DEFAULT 0 COMMENT '其它费用金额',
    `is_deleted`           tinyint(1) DEFAULT 0 COMMENT '是否删除 0-否 1-是',
    `create_time`          timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`          timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '车贷计算表';