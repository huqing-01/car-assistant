package com.huqing.common.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.sql.Timestamp;

/**
 * @Description 统计个数的公共类
 * @Author huqing
 * @Date 2025/6/17 16:15
 **/
@Data
public class GroupByCount {

    @Schema(name = "id", description = "id")
    private Long id;

    @Schema(name = "num", description = "数量")
    private Integer num;

    @Schema(name = "time", description = "时间")
    private Timestamp time;
}
