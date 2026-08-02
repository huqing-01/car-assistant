package com.huqing.icu.controller;

import com.huqing.common.base.PagingDto;
import com.huqing.common.utils.R;
import com.huqing.icu.model.entity.CarBusinessConfig;
import com.huqing.icu.service.ICarBusinessConfigService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Description 车辆业务通用配置接口
 * @Author huqing
 * @Date 2026/6/20 15:22
 **/
@Tag(name = "车辆业务通用配置接口")
@RestController
@RequestMapping("/api/car_business_config")
public class CarBusinessConfigController {

    @Autowired
    private ICarBusinessConfigService iCarBusinessConfigService;

    @Operation(summary = "查询列表")
    @GetMapping(value = "/query_list", produces = "application/json")
    public R<PagingDto<CarBusinessConfig>> queryList(@RequestParam String configType) {
        return R.ok(iCarBusinessConfigService.queryList(configType));
    }
}
