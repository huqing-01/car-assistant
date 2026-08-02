package com.huqing.icu.controller;

import com.huqing.common.model.req.IdReq;
import com.huqing.common.utils.R;
import com.huqing.icu.model.req.CarChargeRecordSaveReq;
import com.huqing.icu.service.ICarChargeRecordService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Description 充电记录接口
 * @Author huqing
 * @Date 2026/6/20 17:50
 **/
@Tag(name = "充电记录接口")
@RestController
@RequestMapping("/api/car_charge_record")
public class CarChargeRecordController {

    @Autowired
    private ICarChargeRecordService iCarChargeRecordService;

    @Operation(summary = "新增或修改充电记录")
    @GetMapping(value = "/save", produces = "application/json")
    public R<Integer> save(@RequestBody CarChargeRecordSaveReq saveReq) {
        return R.ok(iCarChargeRecordService.save(saveReq));
    }

    @Operation(summary = "删除充电记录")
    @GetMapping(value = "/delete", produces = "application/json")
    public R<Integer> delete(@RequestBody IdReq idReq) {
        return R.ok(iCarChargeRecordService.delete(idReq.getId(), null));
    }
}
