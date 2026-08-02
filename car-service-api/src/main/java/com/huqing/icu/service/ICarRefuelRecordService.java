package com.huqing.icu.service;

import com.huqing.icu.model.req.CarRefuelRecordSaveReq;

public interface ICarRefuelRecordService {

    Integer save(CarRefuelRecordSaveReq saveReq);

    Integer delete(Long id, Long userId);
}
