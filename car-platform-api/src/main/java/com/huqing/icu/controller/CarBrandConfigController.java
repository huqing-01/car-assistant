package com.huqing.icu.controller;

import com.huqing.common.base.PagingDto;
import com.huqing.common.model.req.IdReq;
import com.huqing.common.model.req.IdsReq;
import com.huqing.common.utils.R;
import com.huqing.icu.model.entity.CarBrandConfig;
import com.huqing.icu.model.req.CarBrandConfigListQueryReq;
import com.huqing.icu.model.req.CarBrandConfigSaveReq;
import com.huqing.icu.service.ICarBrandConfigService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Description 汽车品牌接口
 * @Author huqing
 * @Date 2026/7/1 18:24
 **/
@Tag(name = "汽车品牌接口")
@RestController
@RequestMapping("/api/car_brand_config")
public class CarBrandConfigController {

    @Autowired
    private ICarBrandConfigService iCarBrandConfigService;

    @Operation(summary = "新增或修改")
    @PostMapping(value = "/save", produces = "application/json")
    public R<Integer> save(@Valid @RequestBody CarBrandConfigSaveReq saveReq, HttpServletRequest request) {
        Long userId = 9600L;
        saveReq.setUserId(userId);
        return R.ok(iCarBrandConfigService.save(saveReq));
    }

    @Operation(summary = "删除")
    @PostMapping(value = "/delete", produces = "application/json")
    public R<Integer> delete(@Valid @RequestBody IdsReq idsReq, HttpServletRequest request) {
        return R.ok(iCarBrandConfigService.delete(idsReq.getIdList()));
    }

    @Operation(summary = "修改状态")
    @PostMapping(value = "/update_status", produces = "application/json")
    public R<Integer> updateStatus(@Valid @RequestBody IdReq idReq, HttpServletRequest request) {
        return R.ok(iCarBrandConfigService.updateStatus(idReq.getId()));
    }

    @Operation(summary = "查询列表")
    @PostMapping(value = "/query_list", produces = "application/json")
    public R<PagingDto<CarBrandConfig>> queryList(@Valid @RequestBody CarBrandConfigListQueryReq queryReq, HttpServletRequest request) {
        return R.ok(iCarBrandConfigService.queryList(queryReq));
    }
}
