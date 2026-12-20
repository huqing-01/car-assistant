package com.huqing.icu.controller;

import com.huqing.common.enums.BusinessResponseCodeEnum;
import com.huqing.common.exceptions.BusinessException;
import com.huqing.common.utils.R;
import com.huqing.icu.model.entity.BizDictItem;
import com.huqing.icu.service.IBizDictItemService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @Description 字典项接口
 * @Author huqing
 * @Date 2026/9/13 18:28
 **/
@Tag(name = "车辆业务通用配置接口")
@RestController
@RequestMapping("/api/biz_dict_item")
public class BizDictItemController {

    @Autowired
    private IBizDictItemService iBizDictItemService;

    @Operation(summary = "查询列表")
    @GetMapping(value = "/query_by_dict_code", produces = "application/json")
    public R<List<BizDictItem>> queryByDictCode(@RequestParam(required = false) String dictCode) {
        if (dictCode == null || dictCode.trim().isEmpty()) {
            throw new BusinessException(BusinessResponseCodeEnum.DATA_NOT_EXIST.getCode(), "字典不存在，请检查");
        }
        return R.ok(iBizDictItemService.queryByDictCode(dictCode.trim()));
    }
}
