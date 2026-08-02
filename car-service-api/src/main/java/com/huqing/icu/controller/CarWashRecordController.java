package com.huqing.icu.controller;

import com.huqing.common.model.req.IdReq;
import com.huqing.common.utils.R;
import com.huqing.icu.model.req.CarWashRecordSaveReq;
import com.huqing.icu.service.ICarWashRecordService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Description 洗车记录接口
 * @Author huqing
 * @Date 2026/6/20 22:15
 **/
@Tag(name = "洗车记录接口")
@RestController
@RequestMapping("/api/car_wash_record")
public class CarWashRecordController {

    @Autowired
    private ICarWashRecordService iCarWashRecordService;

    @Operation(summary = "新增或修改洗车记录")
    @GetMapping(value = "/save", produces = "application/json")
    public R<Integer> save(@RequestBody CarWashRecordSaveReq saveReq) {
        return R.ok(iCarWashRecordService.save(saveReq));
    }

    @Operation(summary = "删除洗车记录")
    @GetMapping(value = "/delete", produces = "application/json")
    public R<Integer> delete(@RequestBody IdReq idReq) {
        return R.ok(iCarWashRecordService.delete(idReq.getId(), null));
    }
}
