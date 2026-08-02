package com.huqing.icu.controller;

import com.huqing.common.base.PagingDto;
import com.huqing.common.model.req.IdReq;
import com.huqing.common.model.req.IdsReq;
import com.huqing.common.utils.R;
import com.huqing.icu.model.entity.CarVersionColorConfig;
import com.huqing.icu.model.req.CarVersionColorConfigListQueryReq;
import com.huqing.icu.model.req.CarVersionColorConfigSaveReq;
import com.huqing.icu.service.ICarVersionColorConfigService;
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
 * @Description 汽车版本颜色接口
 * @Author huqing
 * @Date 2026/8/2 23:59
 **/
@Tag(name = "汽车版本颜色接口")
@RestController
@RequestMapping("/api/car_version_color_config")
public class CarVersionColorConfigController {

    @Autowired
    private ICarVersionColorConfigService iCarVersionColorConfigService;

    @Operation(summary = "新增或修改")
    @PostMapping(value = "/save", produces = "application/json")
    public R<Integer> save(@Valid @RequestBody CarVersionColorConfigSaveReq saveReq, HttpServletRequest request) {
        return R.ok(iCarVersionColorConfigService.save(saveReq));
    }

    @Operation(summary = "删除")
    @PostMapping(value = "/delete", produces = "application/json")
    public R<Integer> delete(@Valid @RequestBody IdsReq idsReq, HttpServletRequest request) {
        return R.ok(iCarVersionColorConfigService.delete(idsReq.getIdList()));
    }

    @Operation(summary = "修改状态")
    @PostMapping(value = "/update_status", produces = "application/json")
    public R<Integer> updateStatus(@Valid @RequestBody IdReq idReq, HttpServletRequest request) {
        return R.ok(iCarVersionColorConfigService.updateStatus(idReq.getId()));
    }

    @Operation(summary = "查询列表")
    @PostMapping(value = "/query_list", produces = "application/json")
    public R<PagingDto<CarVersionColorConfig>> queryList(@Valid @RequestBody CarVersionColorConfigListQueryReq queryReq, HttpServletRequest request) {
        return R.ok(iCarVersionColorConfigService.queryList(queryReq));
    }
}
