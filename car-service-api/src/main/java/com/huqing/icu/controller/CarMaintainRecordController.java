package com.huqing.icu.controller;

import com.huqing.common.model.req.IdReq;
import com.huqing.common.utils.R;
import com.huqing.icu.model.req.CarMaintainRecordSaveReq;
import com.huqing.icu.service.ICarMaintainRecordService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Description 保养记录接口
 * @Author huqing
 * @Date 2026/6/20 21:45
 **/
@Tag(name = "保养记录接口")
@RestController
@RequestMapping("/api/car_maintain_record")
public class CarMaintainRecordController {

    @Autowired
    private ICarMaintainRecordService iCarMaintainRecordService;

    @Operation(summary = "新增或修改保养记录")
    @GetMapping(value = "/save", produces = "application/json")
    public R<Integer> save(@RequestBody CarMaintainRecordSaveReq saveReq) {
        return R.ok(iCarMaintainRecordService.save(saveReq));
    }

    @Operation(summary = "删除保养记录")
    @GetMapping(value = "/delete", produces = "application/json")
    public R<Integer> delete(@RequestBody IdReq idReq) {
        return R.ok(iCarMaintainRecordService.delete(idReq.getId(), null));
    }
}
