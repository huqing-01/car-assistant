package com.huqing.icu.controller;

import com.huqing.common.base.PagingDto;
import com.huqing.common.utils.R;
import com.huqing.icu.model.entity.CarExpenseRecord;
import com.huqing.icu.model.req.CarExpenseRecordIdReq;
import com.huqing.icu.model.req.CarExpenseRecordListQueryReq;
import com.huqing.icu.model.req.CarExpenseRecordSaveReq;
import com.huqing.icu.model.req.CarExpenseStatQueryReq;
import com.huqing.icu.model.vo.CarExpenseSummaryVo;
import com.huqing.icu.model.vo.CarExpenseTypeStatVo;
import com.huqing.icu.service.ICarExpenseRecordService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @Description 汽车消费记录接口
 * @Author huqing
 * @Date 2026/12/17 22:35
 **/
@Tag(name = "汽车消费记录接口")
@RestController
@RequestMapping("/api/car_expense_record")
public class CarExpenseRecordController extends BaseController {

    @Autowired
    private ICarExpenseRecordService iCarExpenseRecordService;

    @Operation(summary = "新增或修改消费记录（id为空表示新增，不为空表示修改）")
    @PostMapping(value = "/save", produces = "application/json")
    public R<Integer> save(HttpServletRequest request, @Valid @RequestBody CarExpenseRecordSaveReq saveReq) {
        return R.ok(iCarExpenseRecordService.save(checkAndGetUserId(request), saveReq));
    }

    @Operation(summary = "分页查询消费记录列表（按id倒序，每页20条）")
    @PostMapping(value = "/query_list", produces = "application/json")
    public R<PagingDto<CarExpenseRecord>> queryList(HttpServletRequest request,
                                                    @Valid @RequestBody CarExpenseRecordListQueryReq queryReq) {
        return R.ok(iCarExpenseRecordService.queryList(checkAndGetUserId(request), queryReq));
    }

    @Operation(summary = "删除消费记录")
    @PostMapping(value = "/delete", produces = "application/json")
    public R<Integer> delete(HttpServletRequest request, @Valid @RequestBody CarExpenseRecordIdReq idReq) {
        return R.ok(iCarExpenseRecordService.delete(checkAndGetUserId(request), idReq));
    }

    @Operation(summary = "查询消费总金额及总笔数（time传年份或年月，不传查全部；carId不传查全部车辆）")
    @PostMapping(value = "/query_summary", produces = "application/json")
    public R<CarExpenseSummaryVo> querySummary(HttpServletRequest request,
                                               @Valid @RequestBody CarExpenseStatQueryReq queryReq) {
        return R.ok(iCarExpenseRecordService.querySummary(checkAndGetUserId(request), queryReq));
    }

    @Operation(summary = "按消费类型统计金额、次数及金额占比（time传年份或年月，不传查全部；carId不传查全部车辆）")
    @PostMapping(value = "/query_type_stat", produces = "application/json")
    public R<List<CarExpenseTypeStatVo>> queryTypeStat(HttpServletRequest request,
                                                       @Valid @RequestBody CarExpenseStatQueryReq queryReq) {
        return R.ok(iCarExpenseRecordService.queryTypeStat(checkAndGetUserId(request), queryReq));
    }
}
