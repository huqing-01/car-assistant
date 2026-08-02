package com.huqing.icu.controller;

import com.huqing.common.base.PagingDto;
import com.huqing.common.model.req.IdReq;
import com.huqing.common.model.req.IdsReq;
import com.huqing.common.utils.R;
import com.huqing.icu.model.entity.CarYearConfig;
import com.huqing.icu.model.req.CarYearConfigListQueryReq;
import com.huqing.icu.model.req.CarYearConfigSaveReq;
import com.huqing.icu.service.ICarYearConfigService;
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
 * @Description 汽车年款接口
 * @Author huqing
 * @Date 2026/8/2 23:59
 **/
@Tag(name = "汽车年款接口")
@RestController
@RequestMapping("/api/car_year_config")
public class CarYearConfigController {

    @Autowired
    private ICarYearConfigService iCarYearConfigService;

    @Operation(summary = "新增或修改")
    @PostMapping(value = "/save", produces = "application/json")
    public R<Integer> save(@Valid @RequestBody CarYearConfigSaveReq saveReq, HttpServletRequest request) {
        return R.ok(iCarYearConfigService.save(saveReq));
    }

    @Operation(summary = "删除")
    @PostMapping(value = "/delete", produces = "application/json")
    public R<Integer> delete(@Valid @RequestBody IdsReq idsReq, HttpServletRequest request) {
        return R.ok(iCarYearConfigService.delete(idsReq.getIdList()));
    }

    @Operation(summary = "修改状态")
    @PostMapping(value = "/update_status", produces = "application/json")
    public R<Integer> updateStatus(@Valid @RequestBody IdReq idReq, HttpServletRequest request) {
        return R.ok(iCarYearConfigService.updateStatus(idReq.getId()));
    }

    @Operation(summary = "查询列表")
    @PostMapping(value = "/query_list", produces = "application/json")
    public R<PagingDto<CarYearConfig>> queryList(@Valid @RequestBody CarYearConfigListQueryReq queryReq, HttpServletRequest request) {
        return R.ok(iCarYearConfigService.queryList(queryReq));
    }
}
