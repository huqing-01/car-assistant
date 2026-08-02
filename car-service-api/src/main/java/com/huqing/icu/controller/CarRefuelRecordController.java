package com.huqing.icu.controller;

import com.huqing.common.model.req.IdReq;
import com.huqing.common.utils.R;
import com.huqing.icu.model.req.CarRefuelRecordSaveReq;
import com.huqing.icu.service.ICarRefuelRecordService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Description 加油记录接口
 * @Author huqing
 * @Date 2026/6/20 21:04
 **/
@Tag(name = "加油记录接口")
@RestController
@RequestMapping("/api/car_refuel_record")
public class CarRefuelRecordController {

    @Autowired
    private ICarRefuelRecordService iCarRefuelRecordService;

    @Operation(summary = "新增或修改加油记录")
    @GetMapping(value = "/save", produces = "application/json")
    public R<Integer> save(@RequestBody CarRefuelRecordSaveReq saveReq) {
        return R.ok(iCarRefuelRecordService.save(saveReq));
    }

    @Operation(summary = "删除加油记录")
    @GetMapping(value = "/delete", produces = "application/json")
    public R<Integer> delete(@RequestBody IdReq idReq) {
        return R.ok(iCarRefuelRecordService.delete(idReq.getId(), null));
    }
}
