package com.huqing.icu.model.req;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * @Description
 * @Author huqing
 * @Date 2026/9/13 13:47
 **/
@Schema(name = "BizDictSaveReq", description = "新增或修改业务字段的请求类")
@Data
public class BizDictSaveReq {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "字典编码")
    private String dictCode;

    @NotBlank
    @Schema(description = "字典名称")
    private String dictName;

    @Schema(description = "备注")
    private String remark;
}
