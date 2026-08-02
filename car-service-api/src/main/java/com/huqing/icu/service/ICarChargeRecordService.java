package com.huqing.icu.service;

import com.huqing.icu.model.req.CarChargeRecordSaveReq;

public interface ICarChargeRecordService {

    Integer save(CarChargeRecordSaveReq saveReq);

    Integer delete(Long id, Long userId);


}
