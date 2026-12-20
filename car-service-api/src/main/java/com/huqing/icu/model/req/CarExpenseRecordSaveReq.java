package com.huqing.icu.model.req;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @Description 新增或修改汽车消费记录的请求类
 * @Author huqing
 * @Date 2026/12/17 22:35
 **/
@Schema(name = "CarExpenseRecordSaveReq", description = "新增或修改汽车消费记录的请求类")
@Data
public class CarExpenseRecordSaveReq {

    @Schema(name = "id", description = "消费记录主键id，新增时不传，修改时必传")
    private Long id;

    // 此字段前端不需要传，后端自行获取
    @Schema(name = "userId", description = "用户id", hidden = true)
    private Long userId;

    @NotNull(message = "车辆ID不能为空")
    @Schema(name = "carId", description = "汽车ID")
    private Long carId;

    @NotBlank(message = "消费日期不能为空")
    @Pattern(regexp = "^\\d{4}-\\d{2}-\\d{2}$", message = "消费日期格式不正确，应为YYYY-MM-DD")
    @Schema(name = "date", description = "消费日期，格式为YYYY-MM-DD，如2026-12-17")
    private String date;

    @NotNull(message = "消费金额不能为空")
    @DecimalMin(value = "0.01", message = "消费金额必须大于0")
    @Digits(integer = 8, fraction = 2, message = "消费金额最多8位整数、最多2位小数")
    @Schema(name = "amount", description = "消费金额")
    private BigDecimal amount;

    /**
     * @see com.huqing.icu.enums.CarExpenseTypeEnum
     */
    @NotBlank(message = "消费类型不能为空")
    @Schema(name = "type", description = "消费类型 charge-充电费 fuel-加油费 parking-停车费 highway-高速费 wash-洗车费 maintenance-保养费 insurance-保险费 repair-维修费 violation_fine-违章罚款 modification_parts-改装配件 other-其它")
    private String type;

    /**
     * @see com.huqing.icu.enums.CarChargeTypeEnum
     */
    @Schema(name = "chargeType", description = "充电类型 quick_charge-快充 slow_charge-慢充 home_charge-家充 flash_charge-闪充 battery_swap-换电，选填")
    private String chargeType;

    /**
     * @see com.huqing.icu.enums.CarFuelTypeEnum
     */
    @Schema(name = "fuelType", description = "汽油类型 92# 95# 98#，选填")
    private String fuelType;

    @DecimalMin(value = "0", message = "单价不能小于0")
    @Digits(integer = 8, fraction = 2, message = "单价最多8位整数、最多2位小数")
    @Schema(name = "unitPrice", description = "单价，选填，不传默认为0")
    private BigDecimal unitPrice;

    @Size(max = 50, message = "消费地点长度不能超过50")
    @Schema(name = "location", description = "消费地点，选填")
    private String location;

    @Size(max = 50, message = "备注长度不能超过50")
    @Schema(name = "remark", description = "备注，选填")
    private String remark;
}
