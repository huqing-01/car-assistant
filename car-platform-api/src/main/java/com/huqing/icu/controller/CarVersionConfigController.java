package com.huqing.icu.controller;

import com.huqing.common.base.PagingDto;
import com.huqing.common.model.req.IdReq;
import com.huqing.common.model.req.IdsReq;
import com.huqing.common.utils.R;
import com.huqing.icu.model.entity.CarVersionConfig;
import com.huqing.icu.model.req.CarVersionConfigListQueryReq;
import com.huqing.icu.model.req.CarVersionConfigSaveReq;
import com.huqing.icu.service.ICarVersionConfigService;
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
 * @Description 汽车版本接口
 * @Author huqing
 * @Date 2026/8/2 23:59
 **/
@Tag(name = "汽车版本接口")
@RestController
@RequestMapping("/api/car_version_config")
public class CarVersionConfigController {

    @Autowired
    private ICarVersionConfigService iCarVersionConfigService;

    @Operation(summary = "新增或修改")
    @PostMapping(value = "/save", produces = "application/json")
    public R<Integer> save(@Valid @RequestBody CarVersionConfigSaveReq saveReq, HttpServletRequest request) {
        return R.ok(iCarVersionConfigService.save(saveReq));
    }

    @Operation(summary = "删除")
    @PostMapping(value = "/delete", produces = "application/json")
    public R<Integer> delete(@Valid @RequestBody IdsReq idsReq, HttpServletRequest request) {
        return R.ok(iCarVersionConfigService.delete(idsReq.getIdList()));
    }

    @Operation(summary = "修改状态")
    @PostMapping(value = "/update_status", produces = "application/json")
    public R<Integer> updateStatus(@Valid @RequestBody IdReq idReq, HttpServletRequest request) {
        return R.ok(iCarVersionConfigService.updateStatus(idReq.getId()));
    }

    @Operation(summary = "查询列表")
    @PostMapping(value = "/query_list", produces = "application/json")
    public R<PagingDto<CarVersionConfig>> queryList(@Valid @RequestBody CarVersionConfigListQueryReq queryReq, HttpServletRequest request) {
        return R.ok(iCarVersionConfigService.queryList(queryReq));
    }
}
