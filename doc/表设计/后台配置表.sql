CREATE TABLE `car_business_config`
(
    `id`          bigint      NOT NULL AUTO_INCREMENT COMMENT '主键id',
    `config_type` varchar(30) NOT NULL COMMENT '配置类型：maintain(保养项目)、charge_platform(充电平台)、expense_type(费用类型)',
    `code`        varchar(30)  DEFAULT '' COMMENT '编码(仅费用类型使用)',
    `name`        varchar(30)  DEFAULT '' COMMENT '名称',
    `icon`        varchar(100) DEFAULT '' COMMENT '图标(仅费用类型使用)',
    `status`      tinyint      DEFAULT 0 COMMENT '总开关 0-关闭 1-启用',
    `is_deleted`  tinyint      DEFAULT 0 COMMENT '是否删除 0-否 1-是',
    `create_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '车辆业务通用配置表';

--- 使用 费用编号，是因为汽车消费表里不能只存费用类型id，因为一旦费用类型删了又重建，则汽车消费表里的费用id就会变，所以得存费用类型

--- 有充电费、加油费、停车费、过路费、洗车费、保养费、保险费、维修费、违章罚款、改装配件、其他