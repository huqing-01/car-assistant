package com.huqing.common.model.req;


import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * @Description 公共的删除请求类
 * @Author huqing
 * @Date 2025/4/27 15:00
 **/
//@ApiModel("公共的删除请求类")
@Schema(name = "DeleteReq", description = "公共的删除请求类")
@Data
public class DeleteReq {

    @NotNull
    @Schema(description = "主键ID集合")
    private List<Long> idList;
}
