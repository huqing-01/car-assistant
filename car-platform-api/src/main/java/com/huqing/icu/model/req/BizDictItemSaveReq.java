package com.huqing.icu.model.req;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * @Description 新增或修改业务字典项的请求类
 * @Author huqing
 * @Date 2026/9/13 13:55
 **/
@Schema(name = "BizDictItemSaveReq", description = "新增或修改业务字典项的请求类")
@Data
public class BizDictItemSaveReq {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "字典编码")
    private String dictCode;

    @Schema(description = "字典项编码")
    private String itemCode;

    @NotBlank
    @Schema(description = "字典项名称")
    private String itemName;

    @Schema(description = "备注")
    private String remark;
}
