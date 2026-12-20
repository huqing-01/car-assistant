package com.huqing.icu.controller;

import com.huqing.common.base.PagingDto;
import com.huqing.common.model.req.IdReq;
import com.huqing.common.model.req.IdsReq;
import com.huqing.common.utils.R;
import com.huqing.icu.model.entity.BizDictItem;
import com.huqing.icu.model.req.BizDictItemListQueryReq;
import com.huqing.icu.model.req.BizDictItemSaveReq;
import com.huqing.icu.service.IBizDictItemService;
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
 * @Description 业务字典项接口
 * @Author huqing
 * @Date 2026/9/13 14:29
 **/
@Tag(name = "业务字典项接口")
@RestController
@RequestMapping("/mng/biz_dict_item")
public class BizDictItemController {

    @Autowired
    private IBizDictItemService iBizDictItemService;

    @Operation(summary = "新增或修改")
    @PostMapping(value = "/save", produces = "application/json")
    public R<Integer> save(@RequestBody BizDictItemSaveReq saveReq) {
        return R.ok(iBizDictItemService.save(saveReq));
    }

    @Operation(summary = "查询列表")
    @PostMapping(value = "/query_list", produces = "application/json")
    public R<PagingDto<BizDictItem>> queryList(@RequestBody BizDictItemListQueryReq queryReq) {
        return R.ok(iBizDictItemService.queryList(queryReq));
    }

    @Operation(summary = "修改状态")
    @PostMapping(value = "/update_status", produces = "application/json")
    public R<Integer> updateStatus(@RequestBody IdReq idReq) {
        return R.ok(iBizDictItemService.updateStatus(idReq.getId()));
    }

    @Operation(summary = "删除")
    @PostMapping(value = "/delete", produces = "application/json")
    public R<Integer> delete(@Valid @RequestBody IdsReq idsReq, HttpServletRequest request) {
        return R.ok(iBizDictItemService.delete(idsReq.getIdList()));
    }
}
