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
 * @Description 汽车消费记录接口
 * @Author huqing
 * @Date 2026/6/20 17:40
 **/
@Tag(name = "汽车消费记录接口")
@RestController
@RequestMapping("/api/car_expense_record")
public class CarExpenseRecordController {

    @Autowired
    private ICarChargeRecordService iCarChargeRecordService;

    @Operation(summary = "新增消费记录")
    @GetMapping(value = "/save", produces = "application/json")
    public R<Integer> save(@RequestBody CarChargeRecordSaveReq saveReq) {
        return R.ok(iCarChargeRecordService.save(saveReq));
    }

    @Operation(summary = "删除")
    @GetMapping(value = "/delete", produces = "application/json")
    public R<Integer> delete(@RequestBody IdReq idReq) {
        return R.ok(iCarChargeRecordService.delete(idReq.getId(), null));
    }

}
