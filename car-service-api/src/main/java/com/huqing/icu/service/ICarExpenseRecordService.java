package com.huqing.icu.service;

import com.huqing.icu.model.req.CarExpenseRecordSaveReq;

public interface ICarExpenseRecordService {

    Long save(CarExpenseRecordSaveReq saveReq);

    Integer delete(Long id, Long userId);
}
