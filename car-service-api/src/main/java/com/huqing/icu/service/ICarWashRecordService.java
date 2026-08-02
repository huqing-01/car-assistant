package com.huqing.icu.service;

import com.huqing.icu.model.req.CarWashRecordSaveReq;

public interface ICarWashRecordService {

    Integer save(CarWashRecordSaveReq saveReq);

    Integer delete(Long id, Long userId);
}
