package com.huqing.icu.service;

import com.huqing.icu.model.req.CarWashRecordSaveReq;

public interface ICarPremiumRecordService {

    Integer save(CarWashRecordSaveReq saveReq);

    Integer delete(Long id, Long userId);
}
