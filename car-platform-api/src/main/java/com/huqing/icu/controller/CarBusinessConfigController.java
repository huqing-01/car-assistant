package com.huqing.icu.controller;

import com.huqing.common.base.PagingDto;
import com.huqing.common.model.req.IdReq;
import com.huqing.common.model.req.IdsReq;
import com.huqing.common.utils.R;
import com.huqing.icu.model.entity.CarBusinessConfig;
import com.huqing.icu.model.req.CarBusinessConfigListQueryReq;
import com.huqing.icu.model.req.CarBusinessConfigSaveReq;
import com.huqing.icu.service.ICarBusinessConfigService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Description 车辆业务通用配置接口
 * @Author huqing
 * @Date 2026/6/20 14:52
 **/
@Tag(name = "车辆业务通用配置接口")
@RestController
@RequestMapping("/mng/car_business_config")
public class CarBusinessConfigController {

    @Autowired
    private ICarBusinessConfigService iCarBusinessConfigService;

    @Operation(summary = "查询列表")
    @PostMapping(value = "/query_list", produces = "application/json")
    public R<PagingDto<CarBusinessConfig>> queryList(@RequestBody CarBusinessConfigListQueryReq queryReq) {
        return R.ok(iCarBusinessConfigService.queryList(queryReq));
    }

    @Operation(summary = "新增或修改")
    @PostMapping(value = "/save", produces = "application/json")
    public R<Integer> save(@RequestBody CarBusinessConfigSaveReq saveReq) {
        return R.ok(iCarBusinessConfigService.saveOrUpdate(saveReq));
    }

    @Operation(summary = "删除")
    @PostMapping(value = "/delete", produces = "application/json")
    public R<Integer> delete(@RequestBody IdsReq idsReq) {
        return R.ok(iCarBusinessConfigService.delete(idsReq.getIdList()));
    }

    @Operation(summary = "开启或关闭")
    @PostMapping(value = "/open", produces = "application/json")
    public R<Integer> open(@RequestBody IdReq idReq) {
        return R.ok(iCarBusinessConfigService.open(idReq.getId()));
    }
}
