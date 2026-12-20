package com.huqing.icu.service;

import com.huqing.common.base.PagingDto;
import com.huqing.icu.model.entity.CarExpenseRecord;
import com.huqing.icu.model.req.CarExpenseRecordIdReq;
import com.huqing.icu.model.req.CarExpenseRecordListQueryReq;
import com.huqing.icu.model.req.CarExpenseRecordSaveReq;
import com.huqing.icu.model.req.CarExpenseStatQueryReq;
import com.huqing.icu.model.vo.CarExpenseSummaryVo;
import com.huqing.icu.model.vo.CarExpenseTypeStatVo;

import java.util.List;

public interface ICarExpenseRecordService {

    Integer save(Long userId, CarExpenseRecordSaveReq saveReq);

    PagingDto<CarExpenseRecord> queryList(Long userId, CarExpenseRecordListQueryReq queryReq);

    Integer delete(Long userId, CarExpenseRecordIdReq idReq);

    CarExpenseSummaryVo querySummary(Long userId, CarExpenseStatQueryReq queryReq);

    List<CarExpenseTypeStatVo> queryTypeStat(Long userId, CarExpenseStatQueryReq queryReq);
}
