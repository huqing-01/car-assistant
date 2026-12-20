package com.huqing.icu.service;

import com.huqing.common.base.PagingDto;
import com.huqing.icu.model.entity.CarExpenseRecord;
import com.huqing.icu.model.req.CarExpenseRecordListQueryReq;
import com.huqing.icu.model.req.CarExpenseRecordSaveReq;
import com.huqing.icu.model.req.CarExpenseStatQueryReq;
import com.huqing.icu.model.vo.CarExpenseSummaryResp;
import com.huqing.icu.model.vo.CarExpenseTypeStatResp;

import java.util.List;

public interface ICarExpenseRecordService {

    Integer save(CarExpenseRecordSaveReq saveReq);

    PagingDto<CarExpenseRecord> queryList(CarExpenseRecordListQueryReq queryReq);

    Integer delete(Long id, Long userId);

    CarExpenseSummaryResp querySummary(CarExpenseStatQueryReq queryReq);

    List<CarExpenseTypeStatResp> queryTypeStat(CarExpenseStatQueryReq queryReq);
}
