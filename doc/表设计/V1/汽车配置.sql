CREATE TABLE `car_brand_config`
(
    `id`          bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键id',
    `parent_id`   bigint(20) DEFAULT 0 COMMENT '父级品牌id，0表示一级品牌',
    `brand_name`  varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT '' COMMENT '品牌名称',
    `status`      tinyint(1) DEFAULT 0 COMMENT '总开关 0-关闭 1-启用',
    `is_deleted`  tinyint(1) DEFAULT 0 COMMENT '是否删除 0-否 1-是',
    `create_by`   bigint(20) NOT NULL COMMENT '创建人id',
    `update_by`   bigint(20) DEFAULT NULL COMMENT '修改人id',
    `create_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    PRIMARY KEY (`id`),
    INDEX         `idx_parent_id` (`parent_id`)
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '汽车品牌配置';

CREATE TABLE `car_series_config`
(
    `id`          bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键id',
    `brand_id`    bigint(20) NOT NULL COMMENT '品牌id',
    `series_name` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT '' COMMENT '车系名称',
    `status`      tinyint(1) DEFAULT 0 COMMENT '总开关 0-关闭 1-启用',
    `is_deleted`  tinyint(1) DEFAULT 0 COMMENT '是否删除 0-否 1-是',
    `create_by`   bigint(20) NOT NULL COMMENT '创建人id',
    `update_by`   bigint(20) DEFAULT NULL COMMENT '修改人id',
    `create_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    PRIMARY KEY (`id`),
    INDEX         `idx_brand_id` (`brand_id`)
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '车系配置表';

CREATE TABLE `car_year_config`
(
    `id`          bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键id',
    `series_id`   bigint(20) NOT NULL COMMENT '所属车系id',
    `year`        int(8) NOT NULL COMMENT '年款，比如2027',
    `status`      tinyint(1) DEFAULT 0 COMMENT '总开关 0-关闭 1-启用',
    `is_deleted`  tinyint(1) DEFAULT 0 COMMENT '是否删除 0-否 1-是',
    `create_by`   bigint(20) NOT NULL COMMENT '创建人id',
    `update_by`   bigint(20) DEFAULT NULL COMMENT '修改人id',
    `create_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    PRIMARY KEY (`id`),
    INDEX         `idx_series_id` (`series_id`)
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '车系年款配置';

CREATE TABLE `car_version_config`
(
    `id`               bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键id',
    `year_id`          bigint(20) NOT NULL COMMENT '年款id',
    `version_name`     varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT '' COMMENT '版本名称',
    `energy_type`      varchar(10)                                           DEFAULT '' COMMENT 'BEV-纯电 PHEV-插电混动 EREV-增程 ICE-油车',
    `battery_capacity` DECIMAL(10, 2)                                        DEFAULT 0 COMMENT '电池容量，单位kwh，千瓦时',
    `total_range`      int(8) DEFAULT 0 COMMENT '总续航，单位km，千米',
    `status`           tinyint(1) DEFAULT 0 COMMENT '总开关 0-关闭 1-启用',
    `is_deleted`       tinyint(1) DEFAULT 0 COMMENT '是否删除 0-否 1-是',
    `create_by`        bigint(20) NOT NULL COMMENT '创建人id',
    `update_by`        bigint(20) DEFAULT NULL COMMENT '修改人id',
    `create_time`      timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`      timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    PRIMARY KEY (`id`),
    INDEX              `idx_year_id` (`year_id`)
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '车系版本配置';

CREATE TABLE `car_version_color_config`
(
    `id`          bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键id',
    `version_id`  bigint(20) NOT NULL COMMENT '版本id',
    `color_name`  varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT '' COMMENT '颜色名称',
    `color_code`  varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT '' COMMENT '颜色值',
    `status`      tinyint(1) DEFAULT 0 COMMENT '总开关 0-关闭 1-启用',
    `is_deleted`  tinyint(1) DEFAULT 0 COMMENT '是否删除 0-否 1-是',
    `create_by`   bigint(20) NOT NULL COMMENT '创建人id',
    `update_by`   bigint(20) DEFAULT NULL COMMENT '修改人id',
    `create_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    PRIMARY KEY (`id`),
    INDEX         `idx_version_id` (`version_id`)
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '汽车版本颜色配置';

CREATE TABLE `user_car`
(
    `id`          bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键id',
    `user_id`     bigint(20) NOT NULL COMMENT '用户牌id',
    `brand_id`    bigint(20) NOT NULL COMMENT '品牌id',
    `brand_name`  varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT '' COMMENT '品牌名称',
    `series_id`   bigint(20) NOT NULL COMMENT '车系id',
    `series_name` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT '' COMMENT '车系名称',
    `year_id`     bigint(20) NOT NULL COMMENT '年款id',
    `year`        int(8) NOT NULL COMMENT '年款，比如2027',
    `version_id`  bigint(20) NOT NULL COMMENT '版本id',
    `color_id`    varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT '' COMMENT '颜色颜色',
    `color_name`  varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT '' COMMENT '颜色名称',
    `color_code`  varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT '' COMMENT '颜色值',
    `is_deleted`  tinyint(1) DEFAULT 0 COMMENT '是否删除 0-否 1-是',
    `create_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    PRIMARY KEY (`id`),
    INDEX         `idx_user_id` (`user_id`)
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '用户汽车表';




