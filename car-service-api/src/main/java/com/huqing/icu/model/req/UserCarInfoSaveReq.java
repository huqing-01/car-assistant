package com.huqing.icu.model.req;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.Data;

/**
 * @Description 新增或修改车辆信息的请求类
 * @Author huqing
 * @Date 2026/12/17 21:55
 **/
@Schema(name = "UserCarInfoSaveReq", description = "新增或修改车辆信息的请求类")
@Data
public class UserCarInfoSaveReq {

    @Schema(name = "id", description = "车辆主键id，新增时不传，修改时必传")
    private Long id;

    @NotBlank(message = "车辆名称不能为空")
    @Size(max = 30, message = "车辆名称长度不能超过30")
    @Schema(name = "name", description = "车辆名称")
    private String name;

    // 此字段前端不需要传，后端自行获取
    @Schema(name = "userId", description = "用户id", hidden = true)
    private Long userId;

    @Size(max = 30, message = "车牌号长度不能超过30")
    @Schema(name = "licensePlateNumber", description = "车牌号，选填")
    private String licensePlateNumber;

    @Size(max = 20, message = "购车日期长度不能超过20")
    @Pattern(regexp = "^(\\d{4}-\\d{2}-\\d{2})?$", message = "购车日期格式不正确，应为YYYY-MM-DD")
    @Schema(name = "consumeDate", description = "购车日期，选填，格式为YYYY-MM-DD")
    private String consumeDate;

    @Min(value = 0, message = "是否设为默认车辆只能为0或1")
    @Max(value = 1, message = "是否设为默认车辆只能为0或1")
    @Schema(name = "isDefault", description = "是否设为默认车辆 0-否 1-是，选填，新增时不传默认为否")
    private Integer isDefault;
}
