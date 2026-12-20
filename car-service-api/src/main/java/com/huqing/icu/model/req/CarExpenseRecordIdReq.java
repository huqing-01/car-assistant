package com.huqing.icu.model.req;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * @Description 汽车消费记录操作请求类（主键id + 用户ID）
 * @Author huqing
 * @Date 2026/12/17 22:35
 **/
@Schema(name = "CarExpenseRecordIdReq", description = "汽车消费记录操作请求类")
@Data
public class CarExpenseRecordIdReq {

    @NotNull(message = "消费记录ID不能为空")
    @Schema(name = "id", description = "消费记录主键id")
    private Long id;
}
