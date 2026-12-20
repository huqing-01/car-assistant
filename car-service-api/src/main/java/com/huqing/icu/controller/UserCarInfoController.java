package com.huqing.icu.controller;

import com.huqing.common.base.PagingDto;
import com.huqing.common.model.req.IdReq;
import com.huqing.common.utils.R;
import com.huqing.icu.model.entity.UserCarInfo;
import com.huqing.icu.model.req.UserCarInfoListQueryReq;
import com.huqing.icu.model.req.UserCarInfoSaveReq;
import com.huqing.icu.model.vo.UserCarInfoDefaultVo;
import com.huqing.icu.service.IUserCarInfoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * @Description 用户车辆信息接口
 * @Author huqing
 * @Date 2026/12/17 21:55
 **/
@Tag(name = "用户车辆信息接口")
@RestController
@RequestMapping("/api/user_car_info")
public class UserCarInfoController extends BaseController {

    @Autowired
    private IUserCarInfoService iUserCarInfoService;

    @Operation(summary = "新增或修改车辆（id为空表示新增，不为空表示修改）")
    @PostMapping(value = "/save", produces = "application/json")
    public R<Integer> save(HttpServletRequest request, @Valid @RequestBody UserCarInfoSaveReq saveReq) {
        Long userId = checkAndGetUserId(request);
        saveReq.setUserId(userId);
        return R.ok(iUserCarInfoService.save(saveReq));
    }

    @Operation(summary = "分页查询车辆列表（按id倒序，每页20条）")
    @PostMapping(value = "/query_list", produces = "application/json")
    public R<PagingDto<UserCarInfo>> queryList(HttpServletRequest request, @Valid @RequestBody UserCarInfoListQueryReq queryReq) {
        Long userId = checkAndGetUserId(request);
        queryReq.setUserId(userId);
        return R.ok(iUserCarInfoService.queryList(queryReq));
    }

    @Operation(summary = "删除车辆")
    @PostMapping(value = "/delete", produces = "application/json")
    public R<Integer> delete(HttpServletRequest request, @Valid @RequestBody IdReq idReq) {
        Long userId = checkAndGetUserId(request);
        return R.ok(iUserCarInfoService.delete(idReq.getId(), userId));
    }

    @Operation(summary = "设置默认车辆")
    @PostMapping(value = "/set_default", produces = "application/json")
    public R<Integer> setDefault(HttpServletRequest request, @Valid @RequestBody IdReq idReq) {
        Long userId = checkAndGetUserId(request);
        return R.ok(iUserCarInfoService.setDefault(idReq.getId(), userId));
    }

    @Operation(summary = "查询当前用户的默认车辆信息及车辆总数")
    @GetMapping(value = "/query_default", produces = "application/json")
    public R<UserCarInfoDefaultVo> queryDefault(HttpServletRequest request) {
        Long userId = checkAndGetUserId(request);
        return R.ok(iUserCarInfoService.queryDefault(userId));
    }
}
