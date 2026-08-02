package com.huqing.common.model.req;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

/**
 * @Description ID集合公共参数
 * @Author huqing
 * @Date 2026/3/16 19:53
 **/
@Schema(name = "IdListReq", description = "ID集合公共参数")
@Data
public class IdsReq {

    @NotEmpty(message = "idList 不能为空")
    @Schema(name = "idList", description = "主键ID集合")
    private List<Long> idList;
}
