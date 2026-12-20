package com.huqing.icu.controller;

import com.huqing.common.base.PagingDto;
import com.huqing.common.model.req.IdReq;
import com.huqing.common.model.req.IdsReq;
import com.huqing.common.utils.R;
import com.huqing.icu.model.entity.BizDict;
import com.huqing.icu.model.req.BizDictListQueryReq;
import com.huqing.icu.model.req.BizDictSaveReq;
import com.huqing.icu.service.IBizDictService;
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
 * @Description 业务字典接口
 * @Author huqing
 * @Date 2026/9/13 14:29
 **/
@Tag(name = "车辆业务通用配置接口")
@RestController
@RequestMapping("/mng/biz_dict")
public class BizDictController {

    @Autowired
    private IBizDictService iBizDictService;

    @Operation(summary = "新增或修改")
    @PostMapping(value = "/save", produces = "application/json")
    public R<Integer> save(@RequestBody BizDictSaveReq saveReq) {
        return R.ok(iBizDictService.save(saveReq));
    }

    @Operation(summary = "查询列表")
    @PostMapping(value = "/query_list", produces = "application/json")
    public R<PagingDto<BizDict>> queryList(@RequestBody BizDictListQueryReq queryReq) {
        return R.ok(iBizDictService.queryList(queryReq));
    }

    @Operation(summary = "修改状态")
    @PostMapping(value = "/update_status", produces = "application/json")
    public R<Integer> save(@RequestBody IdReq idReq) {
        return R.ok(iBizDictService.updateStatus(idReq.getId()));
    }

    @Operation(summary = "删除")
    @PostMapping(value = "/delete", produces = "application/json")
    public R<Integer> delete(@Valid @RequestBody IdsReq idsReq, HttpServletRequest request) {
        return R.ok(iBizDictService.delete(idsReq.getIdList()));
    }
}
